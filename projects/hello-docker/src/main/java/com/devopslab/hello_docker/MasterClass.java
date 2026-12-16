package com.devopslab.hello_docker;

public class MasterClass{
    private String code;
    private String designation;
    private String niveau;
    private int duree;
    private int tarif;
    private String devise;

    public MasterClass(){

}
    public String getCode(){
        return this.code;
}
    public void setCode(String code){
        this.code=code;
}
    /////////////////////////////
    public String getDesignation(){
        return this.designation;
}
    public void setDesignation(String designation){
        this.designation=designation;
}
    /////////////////////////////
    public String getNiveau(){
        return this.niveau;
}
    public void setNiveau(String niveau){
        this.niveau=niveau;
}
    /////////////////////////////
    public String getDevise(){
        return this.devise;
}
    public void setDevise(String devise){
        this.devise=devise;
}
    /////////////////////////////
    public int getTarif(){
        return this.tarif;
}
    public void setTarif(int tarif){
        this.tarif=tarif;
}
    /////////////////////////////
    public int getDuree(){
        return this.duree;
}
    public void setDuree(int duree){
        this.duree=duree;
        }
}