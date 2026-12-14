package com.zhixue.service.ai;

import com.zhixue.common.BizException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.springframework.web.multipart.MultipartFile;
import java.nio.charset.StandardCharsets;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.zip.ZipInputStream;

public final class FileReaderService {
    private FileReaderService(){}
    public static String parse(MultipartFile file){
        if(file.isEmpty() || file.getSize()>10485760) throw new BizException(1001,"文件为空或超过 10 MB");
        String name=Objects.toString(file.getOriginalFilename(),"").toLowerCase(Locale.ROOT);
        if(name.length()>240 || !name.matches(".+\\.(java|txt|log|md|pdf|docx)")) throw new BizException(1001,"不支持该文件类型");
        String text;
        try {
            if(name.endsWith(".pdf")){
                try(var doc=Loader.loadPDF(file.getBytes())){
                    if(doc.getNumberOfPages()>100) throw new IllegalArgumentException();
                    text=new PDFTextStripper().getText(doc);
                }
            } else if(name.endsWith(".docx")){
                try(var z=new ZipInputStream(file.getInputStream())){
                    byte[] buf=new byte[8192]; int count=0;
                    while(z.getNextEntry()!=null){
                        int n;
                        while((n=z.read(buf))>0) if((count+=n)>25000000) throw new IllegalArgumentException();
                    }
                }
                try(var doc=new XWPFDocument(file.getInputStream());var ex=new XWPFWordExtractor(doc)){
                    text=ex.getText();
                }
            } else text=StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(file.getBytes())).toString();
            if(text.isBlank() || text.indexOf(0)>=0 || text.length()>500000) throw new IllegalArgumentException();
            return text;
        }catch(Exception e){throw new BizException(1001,"请上传 UTF-8 文本或可提取文字的文档（最多 50 万字、PDF 100 页）");}
    }

    public static String excerpt(String body,String question){
        if(body.length()<=4000) return body;
        var parts=new ArrayList<String>();
        for(int i=0;i<body.length();i+=900) parts.add(body.substring(i,Math.min(body.length(),i+1000)));
        var keys=new HashSet<>(RagService.tokens(question));
        parts.sort(Comparator.comparingLong((String p)->RagService.tokens(p).stream().filter(keys::contains).count()
            +(p.contains("Exception") || p.contains("Caused by:")?5:0)).reversed());
        return String.join("\n…\n",parts.subList(0,4));
    }
}