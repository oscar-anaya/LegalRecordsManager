package me.oscaranaya.legalrecordsmanager.models;

/**
 * @author Oscar Anaya
 */

public class MedicalProvider implements Comparable<MedicalProvider>{
    private String providerName;
    private String orderedDate;
    private String providerAddress;
    private String providerFax;
    private String providerEmail;
    private String providerNotes;
    private String providerInstructions;

    public MedicalProvider(String name, String ordered, String address, String fax, String email, String notes, String instructions) {
        this.providerName = name;
        this.orderedDate = ordered;
        this.providerAddress = address;
        this.providerFax = fax;
        this.providerEmail = email;
        this.providerNotes = notes;
        this.providerInstructions = instructions;
    }
    public String getProviderName() {
        return providerName;
    }
    public String getOrderedDate() {
        return orderedDate;
    }
    public void setOrderedDate(String ordered) {
        this.orderedDate = ordered;
    }
    public void setProviderName(String name) {
        this.providerName = name;
    }
    public String getProviderAddress() {
        return providerAddress;
    }
    public void setProviderAddress(String address) {
        this.providerAddress = address;
    }
    public String getProviderFax() {
        return providerFax;
    }
    public void setProviderFax(String fax) {
        this.providerFax = fax;
    }
    public String getProviderEmail() {
        return providerEmail;
    }
    public void setProviderEmail(String email) {
        this.providerEmail = email;
    }
    public String getProviderNotes() {
        return providerNotes;
    }
    public void setProviderNotes(String notes) {
        this.providerNotes = notes;
    }
    public String getProviderInstructions() {
        return providerInstructions;
    }
    public void setProviderInstructions(String instructions) {
        this.providerInstructions = instructions;
    }

    @Override
    public String toString() {
        String providerDetails = String.format("%-11s %-11s %-11s %-11s\n",providerName, orderedDate, providerFax, providerEmail, providerNotes);

        return providerDetails;
    }

    @Override
    public boolean equals(Object userInput) {
        MedicalProvider p2 = (MedicalProvider) userInput;

        if(this.getProviderName().equals(p2.getProviderName()) && this.getProviderAddress().equals(p2.getProviderAddress()))
            return true;
        else
            return false;
    }

    @Override
    public int compareTo(MedicalProvider userInput){
        MedicalProvider p2 = (MedicalProvider) userInput;
        int result = this.getProviderName().compareTo(p2.getProviderName());

        if(result == 0)
            result = this.getProviderAddress().compareTo(p2.getProviderAddress());

        return result;
    }
}
