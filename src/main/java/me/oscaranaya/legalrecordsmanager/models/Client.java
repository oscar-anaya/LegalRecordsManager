package me.oscaranaya.legalrecordsmanager.models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Oscar Anaya
 */

public class Client implements Comparable<Client>{
    private final String caseID;
    private final String accidentDate;
    private final String clientFullName;
    private final String clientDOB;
    private final String clientSSN;
    private String clientAddressBlock;
    private String followUpDate;
    private final String firmName;
    private String clientPhase;
    private String clientPhaseDate;
    private String clientHashtag;
    private List<MedicalProvider> medProvidersList;
    private int numMedItems;

    public Client(String id, String name, String doa, String dob, String ssn, String address, String followUpDate, String firm, String phase, String phaseDate, String Hashtag) {

        this.caseID = id;
        this.accidentDate = doa;
        this.clientFullName = name;
        this.clientDOB = dob;
        this.clientSSN = ssn;
        this.clientAddressBlock = address;
        this.followUpDate = followUpDate;
        this.firmName = firm;
        this.clientPhase = phase;
        this.clientPhaseDate = phaseDate;
        this.clientHashtag = Hashtag;
        this.numMedItems = 0;
        this.medProvidersList = new ArrayList<>();
    }
    public String getCaseID() {
        return caseID;
    }
    public String getAccidentDate() {return accidentDate;}
    public String getClientFullName() {
        return clientFullName;
    }
    public String getClientDOB() {
        return clientDOB;
    }
    public String getClientSSN() {
        return clientSSN;
    }
    public String getClientAddressBlock() {
        return clientAddressBlock;
    }
    public void setClientAddressBlock(String addressBlock) {
        this.clientAddressBlock = addressBlock;
    }
    public String getFollowUpDate() {
        return followUpDate;
    }
    public void setFollowUpDate(String date) {
        this.followUpDate = date;
    }
    public String getFirmName() {
        return firmName;
    }
    public String getClientPhase() {
        return clientPhase;
    }
    public void setClientPhase(String phase) {
        this.clientPhase = phase;
    }
    public String getClientPhaseDate() {
        return clientPhaseDate;
    }
    public void setClientPhaseDate(String date) {
        this.clientPhaseDate = date;
    }
    public int getNumMedItems() {
        return numMedItems;
    }
    public void increaseNumMedItems() {
        numMedItems++;
    }
    public void setNumMedItems(int numItems) {
        this.numMedItems = numItems;
    }
    public List<MedicalProvider> getMedProviders() {
        return medProvidersList;

    }
    public void addMedProvider(MedicalProvider provider) {
        medProvidersList.add(provider);
    }
    public String getClientHashtag() {
        return clientHashtag;
    }
    public void setClientHashtag(String hashtag) {
        this.clientHashtag = hashtag;
    }

    @Override
    public String toString() {
        String clientInfo = String.format("%-11s %-11s %-11s %-11s %-11s\n",clientFullName, clientDOB, clientPhase, clientPhaseDate, numMedItems);

        for (int i = 0; i < medProvidersList.size(); i++) {
            clientInfo += medProvidersList.get(i).toString();
        }

        return clientInfo;
    }

    @Override
    public boolean equals(Object userInput) {
        Client c2 = (Client) userInput;

        return this.getCaseID().equals(c2.getCaseID());
    }

    @Override
    public int compareTo(Client userInput) {
        Client c2 = (Client) userInput;

        int result = this.getCaseID().compareTo(c2.getCaseID());

        return result;
    }

    // Helper method to check if case is old
    public boolean isOldCase(int months) {
        if (this.clientPhaseDate == null || this.clientPhaseDate.isBlank()) {
            return false;
        }
        try {
            // Use the same formatter as the sorting logic
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/y");
            LocalDate phaseDate = LocalDate.parse(this.clientPhaseDate, formatter);

            LocalDate xMonthsAgo = LocalDate.now().minusMonths(months);

            // Returns true if the phase date is before the cutoff date
            return phaseDate.isBefore(xMonthsAgo);

        } catch (Exception e) {
            // Handle parsing errors gracefully
            return false;
        }
    }
}
