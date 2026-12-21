package ru.smoragd.mantis.manager;

import okhttp3.*;

import java.io.IOException;
import java.net.CookieManager;

public class JamesApiHelper extends HelperBase {

    OkHttpClient client;
    public static final MediaType JSON = MediaType.get("application/json");

    public JamesApiHelper(ApplicationManager manager) {
        super(manager);
        client = new OkHttpClient.Builder()
                //запускаем сохранение куков клиентом, чтобы он не "забывал", что выполнил login:
                .cookieJar(new JavaNetCookieJar(new CookieManager()))
                .build();
    }

    public void addUser(String email, String password) {
        RequestBody body = RequestBody.create(String.format("{\"password\":\"%s\"}", password), JSON);
        Request request = new Request.Builder()
                .url(String.format("%s/users/%s", manager.property("james.apiBaseUrl"), email))
                .put(body)
                .build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new RuntimeException("Unexpected code " + response);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String listUsers() {
        Request request = new Request.Builder()
                .url(String.format("%s/users", manager.property("james.apiBaseUrl")))
                .build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new RuntimeException("Unexpected code " + response);
            return response.body().string();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    //метод-аналог метода drain() из MailHelper
    public void drainMailbox(String email, String mailbox) {
        // email и mailbox необходимо закодировать для пути URL
        var encodedEmail = java.net.URLEncoder.encode(email, java.nio.charset.StandardCharsets.UTF_8);
        var encodedMailbox = java.net.URLEncoder.encode(mailbox, java.nio.charset.StandardCharsets.UTF_8);

        Request request = new Request.Builder()
                .url(String.format("%s/users/%s/mailboxes/%s/messages",
                        manager.property("james.apiBaseUrl"), encodedEmail, encodedMailbox))
                .delete()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("Unexpected code " + response);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}

