package it.unipi.lsmsdb.academix.Components.Redundancy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import it.unipi.lsmsdb.academix.Service.RedundancyService;
import lombok.AllArgsConstructor;

@Profile("redundancy")
@Component
@AllArgsConstructor
public class Redundancy {
    @Autowired
    private final RedundancyService redundancyService;
    public void updateNumCitations() {
        try {
            redundancyService.updateNumCitations();
        } catch (Exception e) {
            System.err.println("Error updating number of citations: " + e.getMessage());
        }
    }

    @Scheduled(cron = "0 0 0 * * ?") // Every day at midnight
    public void scheduledUpdateNumCitations() {
        System.out.println("Scheduled update of number of citations started.");
        updateNumCitations();
        System.out.println("Scheduled update of number of citations executed.");
    }
}
