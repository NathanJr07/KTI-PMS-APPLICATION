package com.example.kti_pms.model;

public class TreeModel {

    private String id;
    private String name;
    private String code;
    private String date;
    private String diameter;
    private String location;
    private String pic;
    private String desc;
    private String imageUrl;

    // Firestore membutuhkan constructor kosong
    public TreeModel() {
    }

    public TreeModel(String id, String name, String code, String date, String diameter,
                     String location, String pic, String desc, String imageUrl) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.date = date;
        this.diameter = diameter;
        this.location = location;
        this.pic = pic;
        this.desc = desc;
        this.imageUrl = imageUrl;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getDiameter() { return diameter; }
    public void setDiameter(String diameter) { this.diameter = diameter; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getPic() { return pic; }
    public void setPic(String pic) { this.pic = pic; }

    public String getDesc() { return desc; }
    public void setDesc(String desc) { this.desc = desc; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
