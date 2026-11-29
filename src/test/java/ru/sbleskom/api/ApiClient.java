package ru.sbleskom.api;

public class ApiClient {
    public final CatalogApi catalog = new CatalogApi();
    public final CartApi cart = new CartApi();
    public final ChatApi chat = new ChatApi();
}
