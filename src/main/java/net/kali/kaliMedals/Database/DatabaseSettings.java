package net.kali.kaliMedals.Database;

public class DatabaseSettings {
    public String host;
    public int port;
    public String database;
    public String user;
    public String password;
    public boolean ssl;
    public int poolSize;

    public DatabaseSettings(String host, int port, String database, String user, String password, boolean ssl, int poolSize) {
        this.host = host;
        this.port = port;
        this.database = database;
        this.user = user;
        this.password = password;
        this.ssl = ssl;
        this.poolSize = poolSize;
    }
}
