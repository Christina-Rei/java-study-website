-- 仅供数据库管理员在业务库执行。包含未确认预占，不等于平台实扣。
SET @today = DATE(UTC_TIMESTAMP() + INTERVAL 8 HOUR);
SELECT bill_day, model, COUNT(*) AS requests, SUM(state <> 'settled') AS pending,
       SUM(searches) AS searches, SUM(input_tokens) AS input_tokens,
       SUM(output_tokens) AS output_tokens, SUM(cost_cny) AS estimated_cny
FROM ai_usage WHERE bill_day >= DATE_FORMAT(@today,'%Y-%m-01')
GROUP BY bill_day,model WITH ROLLUP;
SELECT user_id,COUNT(*) AS requests,SUM(cost_cny) AS estimated_cny
FROM ai_usage WHERE bill_day = @today GROUP BY user_id ORDER BY estimated_cny DESC LIMIT 20;
