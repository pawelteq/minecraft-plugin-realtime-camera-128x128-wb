package org.example12.untitled;

public class Obraz {
    String url;

    public Obraz(String url) {
        this.url = url;
    }
    private String getUrl() {
        return url;
    }
    private void setUrl(String url) {
        this.url = url;
    }
    public void Przetworz(){
        String url = getUrl();
    }
}