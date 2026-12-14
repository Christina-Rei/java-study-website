package com.zhixue.service.ai;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import org.springframework.test.util.ReflectionTestUtils;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class DeepSeekClientTest {
    final ObjectMapper json=new ObjectMapper();
    final DeepSeekClient client=new DeepSeekClient(json);
    final TutorService.Lesson lesson=new TutorService.Lesson("代码解释","[1] finally 返回值","",List.of(),List.of(),false);
    HttpServer server;
    volatile String body,auth;
    @BeforeEach void setup() throws Exception{
        server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/chat/completions",x->{
            try(x){
                body=new String(x.getRequestBody().readAllBytes(),StandardCharsets.UTF_8);
                auth=x.getRequestHeaders().getFirst("Authorization");
                if(body.contains("故障")){x.sendResponseHeaders(503,-1);return;}
                x.sendResponseHeaders(200,0);
                var out=x.getResponseBody();
                for(String line:List.of("{\"reasoning_content\":\"模拟摘要\"}","{\"content\":\"返回\"}","{\"content\":\"2 [1]\"}")){
                    out.write(("data: {\"choices\":[{\"delta\":"+line+"}]}\n\n").getBytes(StandardCharsets.UTF_8));
                    out.flush();
                }
                out.write("data: [DONE]\n\n".getBytes(StandardCharsets.UTF_8));
            }
        });
        server.start();
        ReflectionTestUtils.setField(client,"base","http://127.0.0.1:"+server.getAddress().getPort());
        ReflectionTestUtils.setField(client,"key","mock");
        client.model="deepseek-flash";
    }
    @AfterEach void tearDown(){server.stop(0);}
    @Test void separatesThinkingAndAnswer() throws Exception{
        List<String> seen=new ArrayList<>();
        client.stream(new DeepSeekClient.Job(),lesson,List.of(Map.of("role","user","content","上个问题")),"为什么",true,(k,v)->seen.add(k+v));
        assertEquals(List.of("thought模拟摘要","delta返回","delta2 [1]"),seen);
        assertTrue(body.contains("上个问题") && body.contains("finally 返回值"));
        assertEquals("Bearer mock",auth);
        assertTrue(json.readTree(body).path("stream").asBoolean());
    }
    @Test void disabled() throws Exception{
        List<String> seen=new ArrayList<>();
        client.stream(new DeepSeekClient.Job(),lesson,List.of(),"例题",false,(k,v)->seen.add(k));
        assertEquals(List.of("delta","delta"),seen);
        assertEquals("disabled",json.readTree(body).path("thinking").path("type").asText());
    }
    @Test void stopDuringStream() throws Exception{
        var job=new DeepSeekClient.Job();
        List<String> seen=new ArrayList<>();
        assertThrows(java.io.IOException.class,()->client.stream(job,lesson,List.of(),"停止",false,(k,v)->{seen.add(v);job.stop();}));
        assertEquals(List.of("返回"),seen);
    }
    @Test void failure(){
        assertThrows(java.io.IOException.class,()->client.stream(new DeepSeekClient.Job(),lesson,List.of(),"故障",false,(k,v)->fail()));
    }
    @Test void nativeSearchIsOptional() throws Exception{
        var job=new DeepSeekClient.Job();
        job.web=true;
        client.stream(job,lesson,List.of(),"JDK 17",false,(k,v)->{});
        var payload=json.readTree(body);
        assertEquals("deepseek_web_search",payload.at("/tools/0/type").asText());
        assertTrue(payload.at("/stream_options/include_usage").asBoolean());
        assertEquals("unused",job.results.state());
        client.stream(new DeepSeekClient.Job(),lesson,List.of(),"普通问题",false,(k,v)->{});
        assertFalse(json.readTree(body).has("tools"));
    }
    @Test void verifiedSourceDomainsAndCitations() throws Exception{
        var web=new WebResults();
        assertTrue(web.accept(json.readTree("""
            {"server_tool_event":{"type":"call_started"}}
            """)));
        web.accept(json.readTree("""
            {"delta":{"server_tool_calls":[{"calls":[{"status":"completed","sources":[
                {"url":"https://docs.oracle.com.invalid/"},
                {"url":"javascript:alert(1)"},
                {"url":"https://docs.oracle.com/javase/","title":"Java"}
            ]}]}],"annotations":[{"url_citation":{"url":"https://docs.oracle.com/javase/"}}]}}
            """));
        assertEquals("completed",web.state());
        assertEquals(2,web.list().size());
        assertEquals("Java",web.list().get(0).get("title"));
        assertEquals(true,web.list().get(0).get("official"));
        assertEquals(true,web.list().get(0).get("cited"));
        assertEquals(false,web.list().get(1).get("official"));
    }
    @Test void costCountsCacheAndCompletionOnce(){
        var p=new UsageService.Policy("deepseek-flash",20,5,15,new java.math.BigDecimal("5"),
            new java.math.BigDecimal("50"),true,4096,64000,new java.math.BigDecimal("0.04"),
            new java.math.BigDecimal("2"),new java.math.BigDecimal("8"));
        assertEquals("0.00026200",p.cost(100,50,20).toPlainString());
    }
}
