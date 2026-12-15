package com.zhixue.service.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.zhixue.common.BizException;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.*;
import java.util.*;

@Service
@EnableConfigurationProperties(UsageService.Policy.class)
public class UsageService {
    @ConfigurationProperties("zhixue.ai")
    public record Policy(String model,int dailyLimit,int perMinute,int sitePerMinute,BigDecimal dailyBudget,
                         BigDecimal monthlyBudget,boolean webEnabled,int maxOutput,int webReserveTokens,
                         BigDecimal hitPrice,BigDecimal missPrice,BigDecimal outputPrice) {
        public Policy {
            if(dailyLimit<0 || perMinute<0 || sitePerMinute<0 || dailyBudget.signum()<0 || monthlyBudget.signum()<0 ||
                maxOutput<1 || maxOutput>16384 || webReserveTokens<0 ||
                hitPrice.signum()<0 || missPrice.signum()<=0 || outputPrice.signum()<=0)
                throw new IllegalArgumentException("请检查 AI 预算与单价配置");
            if("deepseek-v4-pro".equals(model)){
                hitPrice=hitPrice.max(new BigDecimal("0.30"));
                missPrice=missPrice.max(new BigDecimal("9"));
                outputPrice=outputPrice.max(new BigDecimal("27"));
            }
        }
        BigDecimal cost(long input,long cached,long output){
            return hitPrice.multiply(BigDecimal.valueOf(cached))
                .add(missPrice.multiply(BigDecimal.valueOf(input-cached)))
                .add(outputPrice.multiply(BigDecimal.valueOf(output))).movePointLeft(6)
                .setScale(8,RoundingMode.CEILING);
        }
    }
    private final JdbcTemplate db;
    private final Policy policy;
    private static final ZoneId ZONE=ZoneId.of("Asia/Shanghai");
    public UsageService(JdbcTemplate db,Policy policy){this.db=db;this.policy=policy;}
    public Map<String,Object> status(long user,boolean online){
        var row=db.queryForMap("""
            SELECT count(*) calls, coalesce(sum(input_tokens),0) inputTokens,
              coalesce(sum(output_tokens),0) outputTokens,coalesce(sum(searches),0) searches,
              coalesce(sum(cost_cny),0) cost,coalesce(sum(state<>'settled'),0) pending
              FROM ai_usage WHERE user_id=? AND bill_day=?
            """,user,LocalDate.now(ZONE));
        row.put("online",online);
        row.put("webEnabled",policy.webEnabled());
        row.put("dailyLimit",policy.dailyLimit());
        row.put("perMinute",policy.perMinute());
        return row;
    }
    private int count(String filter,Object... args){
        return db.queryForObject("SELECT count(*) FROM ai_usage WHERE "+filter,Integer.class,args);
    }
    private boolean over(LocalDate from,LocalDate end,BigDecimal hold,BigDecimal cap){
        BigDecimal used=db.queryForObject("SELECT coalesce(sum(cost_cny),0) FROM ai_usage WHERE bill_day>=? AND bill_day<?",
            BigDecimal.class,from,end);
        return used.add(hold).compareTo(cap)>0;
    }
    // 事务在访问上游前提交。并发请求和删除历史都不能绕过已预占的额度。
    @Transactional
    public void reserve(long user,String request,boolean web,int bytes){
        var now=LocalDateTime.now(ZONE);
        var day=now.toLocalDate();
        var month=day.withDayOfMonth(1);
        db.update("INSERT INTO ai_budget_lock VALUES (?) ON DUPLICATE KEY UPDATE month_start=month_start",month);
        db.queryForObject("SELECT month_start FROM ai_budget_lock WHERE month_start=? FOR UPDATE",LocalDate.class,month);
        if(!Set.of("deepseek-flash","deepseek-v4-flash","deepseek-v4-pro").contains(policy.model()))
            throw new BizException(1006,"该模型尚未配置计费策略");
        if(web && !policy.webEnabled()) throw new BizException(1006,"服务器已关闭联网搜索");
        if(count("user_id=? AND request_id=?",user,request)>0) throw new BizException(1005,"请求已处理");
        if(count("user_id=? AND bill_day=?",user,day)>=policy.dailyLimit()) throw new BizException(1006,"今日在线次数已用完，北京时间零点恢复");
        if(count("user_id=? AND started_at>?",user,now.minusMinutes(1))>=policy.perMinute())
            throw new BizException(1006,"请求过于频繁，请一分钟后重试");
        if(count("started_at>?",now.minusMinutes(1))>=policy.sitePerMinute())
            throw new BizException(1006,"站点在线请求过多，请稍后重试");
        long estimatedInput=bytes+1024L+(web?policy.webReserveTokens():0);
        var hold=policy.cost(estimatedInput,0,policy.maxOutput());
        if(over(day,day.plusDays(1),hold,policy.dailyBudget()) || over(month,month.plusMonths(1),hold,policy.monthlyBudget()))
            throw new BizException(1006,"站点剩余预算不足，已暂停本次在线调用");
        db.update("""
            INSERT INTO ai_usage(user_id,request_id,bill_day,started_at,model,web_enabled,state,cost_cny)
            VALUES (?,?,?,?,?,?,'reserved',?)
            """,user,request,day,now,policy.model(),web,hold);
    }
    public void settle(long uid,String request,JsonNode usage){
        if(usage==null || !usage.path("prompt_tokens").canConvertToLong() || !usage.path("completion_tokens").canConvertToLong()
            || usage.path("prompt_tokens").asLong()<=0 || usage.path("completion_tokens").asLong()<0){
            db.update("UPDATE ai_usage SET state='unconfirmed' WHERE user_id=? AND request_id=? AND state='reserved'",uid,request);
            return;
        }
        long in=usage.path("prompt_tokens").asLong(),out=usage.path("completion_tokens").asLong();
        long hit=Math.max(0,Math.min(in,usage.path("prompt_cache_hit_tokens").asLong(usage.path("prompt_tokens_details").path("cached_tokens").asLong())));
        int searches=usage.path("server_tool_use").path("tool_search").asInt();
        db.update("""
            UPDATE ai_usage SET state='settled', input_tokens=?, cached_tokens=?, output_tokens=?,searches=?,cost_cny=?
            WHERE user_id=? AND request_id=? AND state='reserved'
            """,in,hit,out,searches,policy.cost(in,hit,out),uid,request);
    }
}