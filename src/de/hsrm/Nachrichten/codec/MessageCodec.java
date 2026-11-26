package codec;

public class MessageCodec {

    public static String encode(String msg) {
        if (msg == null) {
            return "[ENC][/ENC]";
        }
        return "[ENC]" + msg + "[ENC]";
    }

    public static String decode ( String encoded){
        if(encoded ==null){
            return null; 
        }
        if(encoded.startsWith("[ENC]")&&encoded.endsWIth)
    }

}
