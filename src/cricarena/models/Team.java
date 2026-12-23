package cricarena.models;

public class Team {
    private int id;
    private String name,captain,country;
    public Team(String name,String captain,String country){this(0,name,captain,country);}
    public Team(int id,String name,String captain,String country){this.id=id;this.name=name;this.captain=captain;this.country=country;}
    public int getId(){return id;} public void setId(int id){this.id=id;}
    public String getName(){return name;} public String getCaptain(){return captain;} public String getCountry(){return country;}
}
