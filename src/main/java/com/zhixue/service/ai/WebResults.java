package com.zhixue.service.ai;

import com.fasterxml.jackson.databind.JsonNode;
import java.net.URI;
import java.util.*;

/** 仅接受服务端搜索事件和引用字段。正文中模型拼出的网址不作为来源。 */
final class WebResults {
    private final Map<String,Map<String,Object>> links=new LinkedHashMap<>();
    private boolean started, completed, failed;

    boolean accept(JsonNode choice){
        boolean before=started;
        var event=choice.path("server_tool_event");
        if(event.path("type").asText().equals("call_started")) started=true;
        if(event.path("type").asText().equals("call_completed")) call(event.path("call"));
        var delta=choice.path("delta");
        for(var step:delta.path("server_tool_calls")) for(var c:step.path("calls")) call(c);
        for(var annotation:delta.path("annotations")) add(annotation.path("url_citation"),true);
        return !before && started;
    }
    private void call(JsonNode call){
        started=true;
        if(call.path("status").asText().equals("failed")){failed=true;return;}
        completed=true;
        for(var src:call.path("sources")) add(src,false);
        add(call.path("page"),false);
    }
    private void add(JsonNode src,boolean cited){
        String url=src.path("url").asText("");
        if(url.isBlank() || url.length()>2048) return;
        try{
            URI uri=URI.create(url);
            if(!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost()==null || uri.getUserInfo()!=null) return;
            String host=uri.getHost().toLowerCase(Locale.ROOT);
            boolean official=Set.of("docs.oracle.com","dev.java","openjdk.org","jdk.java.net","bugs.openjdk.org").contains(host)
                ||host.endsWith(".openjdk.org");
            if(links.size()>=80 && !links.containsKey(url)) return;
            var prev=links.get(url);
            if(prev!=null && !cited) return;
            String title=src.path("title").asText("");
            if(title.isBlank()||title.equals(url)) title=prev!=null?prev.get("title").toString():host;
            links.put(url,Map.of("title",title.substring(0,Math.min(240,title.length())),"url",url,
                "host",host,"official",official,"cited",cited));
        }catch(IllegalArgumentException ignored){}
    }
    String state(){
        if(!links.isEmpty() || completed) return "completed";
        return failed?"failed":started?"interrupted":"unused";
    }
    List<Map<String,Object>> list(){
        return links.values().stream().sorted(Comparator.comparingInt(m->
            (Boolean.TRUE.equals(m.get("cited"))?0:2)+(Boolean.TRUE.equals(m.get("official"))?0:1))).limit(12).toList();
    }
}