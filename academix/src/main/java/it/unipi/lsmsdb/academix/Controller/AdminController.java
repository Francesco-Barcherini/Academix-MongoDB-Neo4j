package it.unipi.lsmsdb.academix.Controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.unipi.lsmsdb.academix.DTO.InstitutionDTO;
import it.unipi.lsmsdb.academix.DTO.ResponseWrapper;
import it.unipi.lsmsdb.academix.DTO.UserDTO;
import it.unipi.lsmsdb.academix.DTO.VenueDTO;
import it.unipi.lsmsdb.academix.Service.InstitutionService;
import it.unipi.lsmsdb.academix.Service.VenueService;
import it.unipi.lsmsdb.academix.Service.UserService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;
import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/admin")
@AllArgsConstructor
public class AdminController {
    private final VenueService venueService;
    private final InstitutionService institutionService;
    private final UserService userService;

    ///////////////////////////
    ////     CRUD API     /////
    ///////////////////////////

    // Add new Venue
    @PostMapping("/venues")
    public ResponseEntity<ResponseWrapper<VenueDTO>> addVenue(@RequestBody VenueDTO venueDTO) {
        try {
            VenueDTO addedVenue = venueService.addVenue(venueDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("Venue added successfully.", addedVenue));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding venue: " + e.getMessage(), null));
        }
    }

    // Update Venue
    @PutMapping("/venues/{id}")
    public ResponseEntity<ResponseWrapper<VenueDTO>> updateVenue(@PathVariable String id, @RequestBody VenueDTO venueDTO) {
        try {
            VenueDTO updatedVenue = venueService.updateVenue(id, venueDTO);
            return ResponseEntity.ok(new ResponseWrapper<>("Venue updated successfully.", updatedVenue));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error updating venue: " + e.getMessage(), null));
        }
    }

    // Delete Venue
    @DeleteMapping("/venues/{id}")
    public ResponseEntity<ResponseWrapper<Void>> deleteVenue(@PathVariable String id) {
        try {
            venueService.deleteVenue(id);
            return ResponseEntity.ok(new ResponseWrapper<>("Venue deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting venue: " + e.getMessage(), null));
        }
    }

    // Add new Institution
    @PostMapping("/institutions")
    public ResponseEntity<ResponseWrapper<InstitutionDTO>> addInstitution(@RequestBody InstitutionDTO institutionDTO) {
        try {
            InstitutionDTO addedInstitution = institutionService.addInstitution(institutionDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("Institution added successfully.", addedInstitution));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding institution: " + e.getMessage(), null));
        }
    }

    // Update Institution
    @PutMapping("/institutions/{id}")
    public ResponseEntity<ResponseWrapper<InstitutionDTO>> updateInstitution(@PathVariable String id, @RequestBody InstitutionDTO institutionDTO) {
        try {
            InstitutionDTO updatedInstitution = institutionService.updateInstitution(id, institutionDTO);
            return ResponseEntity.ok(new ResponseWrapper<>("Institution updated successfully.", updatedInstitution));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error updating institution: " + e.getMessage(), null));
        }
    }

    // Delete Institution
    @DeleteMapping("/institutions/{id}")
    public ResponseEntity<ResponseWrapper<Void>> deleteInstitution(@PathVariable String id) {
        try {
            institutionService.deleteInstitution(id);
            return ResponseEntity.ok(new ResponseWrapper<>("Institution deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting institution: " + e.getMessage(), null));
        }
    }

    // Add new User
    @PostMapping("/users")
    public ResponseEntity<ResponseWrapper<UserDTO>> addUser(@RequestBody UserDTO userDTO) {
        try {
            UserDTO addedUser = userService.addUser(userDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("User added successfully.", addedUser));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding user: " + e.getMessage(), null));
        }
    }
}
