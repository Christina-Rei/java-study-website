package com.zhixue.service.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** 小型知识库按请求取快照，导入后立即生效。英文标识符保留完整，中文使用相邻双字。 */
@Service
@RequiredArgsConstructor
public class RagService {
    private final JdbcTemplate db;
    public record Doc(String chunkId,String kp,String title,String text,String url,String keys) {}
    public record Hit(Doc doc,double score) {}
    private static final Pattern WORD = Pattern.compile("[a-z][a-z0-9_]*|[\\p{IsHan}]{2,}");
    static List<String> tokens(String text) {
        var out = new ArrayList<String>();
        var matcher = WORD.matcher(text.toLowerCase(Locale.ROOT));
        while (matcher.find()) {
            String word = matcher.group();
            if (word.charAt(0) < 128) {
                if (!Set.of("java","public","static","void","class","int","main","string","at","com").contains(word)) out.add(word);
            } else for (int i=1;i<word.length();i++) {
                String t = word.substring(i-1,i+1);
                if (!Set.of("怎么","如何","什么","是什","帮我","这个","一下","代码","为什么","为什","的是","一个","可以","分析","解释","讲解","学习","问题","异常").contains(t)) out.add(t);
            }
        }
        return out;
    }
    private static String join(String... values) {
        return Arrays.stream(values).filter(Objects::nonNull).filter(s -> !s.isBlank()).distinct().collect(Collectors.joining("\n"));
    }
    private static String example(String code,String output){
        if(code==null || code.isBlank()) return "";
        return "\n```java\n"+code+"\n```\n"+(output==null||output.isBlank()?"":"预期结果\n\n"+output);
    }
    public List<Doc> corpus() {
        List<Doc> docs = db.query("""
            SELECT c.*, (SELECT MIN(kp_id) FROM chunk_kp WHERE chunk_id=c.chunk_id) kp
            FROM chunk c WHERE c.status='active' ORDER BY c.chunk_id
            """,(r,i)->new Doc(r.getString("chunk_id"),r.getString("kp"),r.getString("title"),
            join(r.getString("text"),example(r.getString("code"),r.getString("code_expected_output"))),
            r.getString("source_url"),r.getString("keywords")));
        db.query("""
            SELECT p.title,p.keywords,p.common_mistakes,c.* FROM knowledge_content c
            JOIN knowledge_point p USING(kp_id) WHERE p.status=1 ORDER BY kp_id
            """, r->{
            String k=r.getString("kp_id"), title=r.getString("title"), keys=r.getString("keywords");
            docs.add(new Doc(k+"-A",k,title,join(r.getString("overview"),r.getString("core_concepts"),
                r.getString("syntax_rules"),r.getString("app_notes")),null,keys));
            docs.add(new Doc(k+"-B",k,title+" · 示例",example(r.getString("code"),r.getString("output")),null,keys));
            docs.add(new Doc(k+"-C",k,title+" · 易错点",join(r.getString("example_question"),r.getString("example_answer"),
                r.getString("example_analysis"),r.getString("common_mistakes")),null,keys));
        });
        docs.removeIf(d->d.text().isBlank());
        return docs;
    }

    public List<Hit> search(String query, String leaf, int limit) {
        String q=query.replace("空指针","空指针 NullPointerException").replace("NPE","NullPointerException")
            .replace("受检异常","受检异常 Exception RuntimeException").replace("unreported exception","unreported exception 受检 捕获 声明")
            .replace("父类","父类 子类").replace("close","close 关闭").replace("异常处理的","异常处理的 try catch ")
            .replace("非受检","非受检 Throwable").replace("异常体系","异常体系 Throwable");
        var terms=new HashSet<>(tokens(q));
        List<Doc> docs=corpus();
        var bags=new ArrayList<Map<String,Integer>>();
        var df=new HashMap<String,Integer>();
        double length=0;
        for(Doc d:docs){
            Map<String,Integer> bag=new HashMap<>();
            for(String token:tokens(join(d.title(),d.keys(),d.text()))) bag.merge(token,1,Integer::sum);
            bags.add(bag);
            length+=bag.values().stream().mapToInt(Integer::intValue).sum();
            bag.keySet().forEach(token->df.merge(token,1,Integer::sum));
        }
        var hits=new ArrayList<Hit>();
        double avg=Math.max(1,length/Math.max(1,docs.size()));
        for(int i=0;i<docs.size();i++){
            Doc d=docs.get(i);
            var bag=bags.get(i);
            double norm=.25+.75*bag.values().stream().mapToInt(Integer::intValue).sum()/avg;
            double score=0;
            String title=d.title().toLowerCase(Locale.ROOT);
            for(String t:terms){
                int tf=bag.getOrDefault(t,0);
                if(tf==0) continue;
                double idf=Math.log(1+(docs.size()-df.get(t)+.5)/(df.get(t)+.5));
                score+=idf*(tf*2.2/(tf+1.2*norm)+(title.contains(t)?1.3:0));
            }
            if(d.chunkId().endsWith("-A")) score*=1.2;
            if(title.contains("空 catch") && (query.contains("空 catch") || query.contains("吞异常"))) score+=24;
            if(title.contains("基本语法") && query.contains("基本语法")) score+=15;
            if(terms.contains("throw") && terms.contains("throws") && title.contains("易混淆")) score+=25;
            if(d.chunkId().startsWith("EX-CH")) score*=1.45;
            if(leaf!=null && leaf.equals(d.kp())) score+=12;
            if(score>=2.0) hits.add(new Hit(d,Math.round(score*100)/100.0));
        }
        hits.sort(Comparator.comparingDouble(Hit::score).reversed());
        return hits.stream().limit(limit).toList();
    }
}