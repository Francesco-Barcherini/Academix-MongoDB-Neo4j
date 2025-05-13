package it.unipi.lsmsdb.academix.Service;

import it.unipi.lsmsdb.academix.DTO.VenueDTO;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

public interface VenueService {
    VenueDTO addVenue(VenueDTO venueDTO) throws AcademixServiceException;
}
