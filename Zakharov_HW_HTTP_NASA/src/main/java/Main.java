

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;

import java.io.*;

public class Main {

    public static void main(String[] args) throws IOException {
        String URL = "https://api.nasa.gov/planetary/apod" +
                "?api_key=36vOGGwbRjvLXq4n36hsHWXLm5osLMubiNVX2kff" +
                "&date=2020-07-17";

        CloseableHttpClient httpClient = HttpClientBuilder.create()
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setConnectTimeout(5000)
                        .setSocketTimeout(30000)
                        .setRedirectsEnabled(false)
                        .build())
                .build();
        HttpGet httpGet = new HttpGet(URL);
        CloseableHttpResponse response = getResponse(httpClient, URL);
        ObjectMapper mapper = new ObjectMapper();
        NasaAnswer nasaAnswer = mapper.readValue(
                response.getEntity().getContent(), NasaAnswer.class);
        String imageUrl = nasaAnswer.getUrl();
        //System.out.println(imageUrl);
        String[] splittedAnswer = imageUrl.split("/");
        //System.out.println(splittedAnswer);
        String filename = splittedAnswer[splittedAnswer.length - 1];
        //System.out.println(filename);
        HttpGet imageRequest = new HttpGet(imageUrl);
        CloseableHttpResponse image = httpClient.execute(imageRequest);
        FileOutputStream fos = new FileOutputStream("images/" + filename);
        image.getEntity().writeTo(fos);
    }

    private static CloseableHttpResponse getResponse(CloseableHttpClient httpClient, String url) throws IOException {
        HttpGet request = new HttpGet(url);
        return httpClient.execute(request);
    }
}
