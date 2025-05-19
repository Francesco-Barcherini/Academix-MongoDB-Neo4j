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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/admin")
@AllArgsConstructor
public class AdminController {
    private final VenueService venueService;
    private final InstitutionService institutionService;
    private final UserService userService;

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
