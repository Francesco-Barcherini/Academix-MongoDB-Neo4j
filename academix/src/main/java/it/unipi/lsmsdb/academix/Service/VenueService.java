package it.unipi.lsmsdb.academix.Service;

import java.util.Collection;
import java.util.Map;

import it.unipi.lsmsdb.academix.DTO.VenueDTO;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

public interface VenueService {
    VenueDTO addVenue(VenueDTO venueDTO) throws AcademixServiceException;
    VenueDTO getVenueById(String id) throws AcademixServiceException;
    VenueDTO updateVenue(String id, VenueDTO venueDTO) throws AcademixServiceException;
    void deleteVenue(String id) throws AcademixServiceException;
    Collection<Map<String, Object>> venueInstitutions(String venue) throws AcademixServiceException;
    

}
