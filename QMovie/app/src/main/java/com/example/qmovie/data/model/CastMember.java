package com.example.qmovie.data.model;

public class CastMember {
    private final int id;
    private final String name;
    private final String character;
    private final String profilePath;

    public CastMember(int id, String name, String character, String profilePath) {
        this.id = id;
        this.name = name;
        this.character = character;
        this.profilePath = profilePath;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCharacter() { return character; }
    public String getProfilePath() { return profilePath; }

    public String getFullProfileUrl() {
        if (profilePath == null || profilePath.isEmpty()) return null;
        return "https://image.tmdb.org/t/p/w500" + profilePath;
    }
}
