package com.mbrats01.cachehunter.ui.home;

public class Caches
{
    String code, name, location, type, status, ownerUsername, description, hint, imageUrl;
    int difficulty;
    float terrain;

    public Caches(String code, String name, String location, String type, String status, int difficulty, float terrain, String ownerUsername, String description, String hint, String imageUrl)
    {
        this.code = code;
        this.name = name;
        this.location = location;
        this.type = type;
        this.status = status;
        this.difficulty = difficulty;
        this.terrain = terrain;
        this.ownerUsername = ownerUsername;
        this.description = description;
        this.hint = hint;
        this.imageUrl = imageUrl;
    }

    // Getters & Setters
    public String getCode()
    {
        return this.code;
    }
    public void setCode(String code)
    {
        this.code = code;
    }

    public String getName()
    {
        return this.name;
    }
    public void setName(String name)
    {
        this.name = name;
    }

    public String getLocation()
    {
        return this.location;
    }
    public void setLocation(String location)
    {
        this.location = location;
    }

    public String getType()
    {
        return this.type;
    }
    public void setType(String type)
    {
        this.type = type;
    }

    public String getStatus()
    {
        return this.status;
    }
    public void setStatus(String status)
    {
        this.status = status;
    }

    public double getDifficulty()
    {
        return this.difficulty;
    }
    public void setDifficulty(int difficulty)
    {
        this.difficulty = difficulty;
    }

    public float getTerrain()
    {
        return this.terrain;
    }
    public void setTerrain(float terrain)
    {
        this.terrain = terrain;
    }

    public String getOwnerUsername()
    {
        return this.ownerUsername;
    }
    public void setOwnerUsername(String ownerUsername)
    {
        this.ownerUsername = ownerUsername;
    }

    public String getDescription()
    {
        return this.description;
    }
    public void setDescription(String description)
    {
        this.description = description;
    }

    public String getHint()
    {
        return this.hint;
    }
    public void setHint(String hint)
    {
        this.hint = hint;
    }

    public String getURL()
    {
        return this.imageUrl;
    }
    public void setURL(String imageUrl)
    {
        this.imageUrl = imageUrl;
    }

}
