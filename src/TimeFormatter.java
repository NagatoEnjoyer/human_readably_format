import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;

public class TimeFormatter {
    public static String formatDuration(long seconds){
        if (seconds == 0){
            return "now";
        }
        if(seconds < 0){
            return ("Time cannot be negative");
        }

        final int MINUTE_IN_SECONDS = 60;
        final int HOUR_IN_SECONDS = 60*MINUTE_IN_SECONDS; //3600
        final int DAY_IN_SECONDS = 24*HOUR_IN_SECONDS; //86400
        final int YEAR_IN_SECONDS = 365*DAY_IN_SECONDS;//31536000

        //seconds = 95356262
        long years = seconds/YEAR_IN_SECONDS; //year = 3
        long remainingSeconds = seconds%YEAR_IN_SECONDS; //remaining = 748262
        long days = remainingSeconds/DAY_IN_SECONDS; //days = 8
        remainingSeconds = remainingSeconds%DAY_IN_SECONDS; //remaining = 57062
        long hours = remainingSeconds/HOUR_IN_SECONDS; //hours = 15
        remainingSeconds = remainingSeconds%HOUR_IN_SECONDS; //remaining = 3062
        long minutes = remainingSeconds/MINUTE_IN_SECONDS; //minutes = 51
        long secs = remainingSeconds%MINUTE_IN_SECONDS; // secs = 2

        List<String> parts = new ArrayList<>();

        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator(' ');
        DecimalFormat df = new DecimalFormat("#,###", symbols);

        if (years > 0) {
            parts.add(df.format(years) + (years > 1 ? " years" : " year"));
        }
        if (days > 0) {
            parts.add(days + (days > 1 ? " days" : " day"));
        }
        if (hours > 0) {
            parts.add(hours + (hours > 1 ? " hours" : " hour"));
        }
        if (minutes > 0) {
            parts.add(minutes + (minutes > 1 ? " minutes" : " minute"));
        }
        if (secs > 0) {
            parts.add(secs + (secs > 1 ? " seconds" : " second"));
        }

        if(parts.size()==1){
           return parts.getFirst();
        }

        List<String> allExceptLast = parts.subList(0,parts.size()-1);
        String firstPart = String.join(", ", allExceptLast);
        String lastPart = parts.getLast();

        return (firstPart + " and " + lastPart);
    }

    static class TimeHandler implements HttpHandler{
        @Override
        public void handle(HttpExchange t) throws IOException{
            String query = t.getRequestURI().getQuery();
            String result = "";
            String inputValue = "";

            if(query != null && query.contains("seconds")){
                try{
                    String[] parts = query.split("=");
                    if(parts.length > 1){
                        inputValue = parts[1];
                        long seconds = Long.parseLong(inputValue);
                        if(seconds < 0){
                            result = "<span style='color:red'>Time cannot be negative.</span>";
                        }else result = formatDuration(seconds);

                    }
                }catch (NumberFormatException e){
                    result = "<span style='color:red'>Invalid number.</span>";
                }
            }
            String response = "<html>" +
                    "<head>" +
                    "<title>Java Time Server</title>" +
                    "<style>" +
                    "body { font-family: sans-serif; display: flex; justify-content: center; padding-top: 50px; background: #f0f2f5; }" +
                    ".box { background: white; padding: 30px; border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.1); width: 400px; text-align: center; }" +
                    "input { padding: 10px; width: 80%; margin: 10px 0; border: 1px solid #ccc; border-radius: 5px; }" +
                    "button { padding: 10px 20px; background: #007bff; color: white; border: none; border-radius: 5px; cursor: pointer; }" +
                    "button:hover { background: #0056b3; }" +
                    ".result { margin-top: 20px; font-weight: bold; font-size: 1.2em; color: #333; }" +
                    "</style>" +
                    "</head>" +
                    "<body>" +
                    "<div class='box'>" +
                    "<h1>Time Formatting</h1>" +
                    "<form method='GET'>" +
                    "<p>Enter seconds :</p>" +
                    "<input type='number' name='seconds' value='" + inputValue + "'>" +
                    "<br><button type='submit'>Submit</button>" +
                    "</form>" +
                    "<div class='result'>" + result + "</div>" +
                    "</div>" +
                    "</body>" +
                    "</html>";
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            t.sendResponseHeaders(200, bytes.length);
            OutputStream os = t.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    public static void main(String[] args) throws IOException{
        int port = 8000;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", new TimeHandler());

        server.setExecutor(null); // Default executor
        System.out.println("Server started!");
        System.out.println("Open http://localhost:" + port + " in your browser.");
        server.start();

        //System.out.println(formatDuration(-60));

    }
}
