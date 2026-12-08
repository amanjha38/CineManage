import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
final class SimplePdf {
    static String safe(String s){return s.replace("\\","\\\\").replace("(","\\(").replace(")","\\)").replaceAll("[^\\x20-\\x7E]","?");}
    static byte[] bytes(String s){return s.getBytes(StandardCharsets.US_ASCII);}
    static void write(Path path,String text)throws IOException{
        StringBuilder stream=new StringBuilder("BT /F1 14 Tf 54 780 Td 20 TL\n");for(String line:text.split("\n",-1)){while(line.length()>62){int pos=line.lastIndexOf(' ',62);if(pos<=0)pos=62;stream.append("(").append(safe(line.substring(0,pos))).append(") Tj T*\n");line=line.substring(pos).stripLeading();}stream.append("(").append(safe(line)).append(") Tj T*\n");}stream.append("ET\n");
        String[] objs={"<< /Type /Catalog /Pages 2 0 R >>","<< /Type /Pages /Kids [3 0 R] /Count 1 >>","<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>","<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>","<< /Length "+bytes(stream.toString()).length+" >>\nstream\n"+stream+"endstream"};
        ByteArrayOutputStream out=new ByteArrayOutputStream();out.write(bytes("%PDF-1.4\n"));int[] offsets=new int[6];for(int i=0;i<5;i++){offsets[i+1]=out.size();out.write(bytes((i+1)+" 0 obj\n"+objs[i]+"\nendobj\n"));}
        int xref=out.size();out.write(bytes("xref\n0 6\n0000000000 65535 f \n"));for(int i=1;i<6;i++)out.write(bytes(String.format(Locale.ROOT,"%010d 00000 n \n",offsets[i])));out.write(bytes("trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n"+xref+"\n%%EOF\n"));Files.write(path,out.toByteArray());
    }
}
