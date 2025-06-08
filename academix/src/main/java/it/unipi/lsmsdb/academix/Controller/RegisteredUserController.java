package it.unipi.lsmsdb.academix.Controller;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import it.unipi.lsmsdb.academix.Config.Security.CustomUserDetails;
import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.DTO.EmbeddedAuthorDTO;
import it.unipi.lsmsdb.academix.DTO.ResponseWrapper;
import it.unipi.lsmsdb.academix.DTO.UserDTO;
import it.unipi.lsmsdb.academix.Service.AuthService;
import it.unipi.lsmsdb.academix.Service.PaperService;
import it.unipi.lsmsdb.academix.Service.AuthorService;
import it.unipi.lsmsdb.academix.Service.UserService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/user")
@AllArgsConstructor
public class RegisteredUserController {
    private final AuthorService authorService;
    private final PaperService paperService;
    private final UserService userService;
    private final AuthService authService;

    // Add new Author
    @PostMapping("/author")
    public ResponseEntity<ResponseWrapper<AuthorDTO>> addAuthor(@RequestBody AuthorDTO authorDTO) {
        try {
            // It is possible to create an Author if you are ADMIN
            // or if you are User without authorId linked
            // in this case, at the end, link the User.authorId to the created Author
            CustomUserDetails userDetails = authService.getCurrentUserDetails();
            if (!userDetails.getIsAdmin() && userDetails.getAuthorId() != null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You are not allowed to create a new author.", null));
            }

            AuthorDTO addedAuthor = authorService.addAuthor(authorDTO);

            // If the user is not an admin, link the created author to the user
            if (!userDetails.getIsAdmin()) {
                userService.linkUserToAuthor(userDetails.getId(), addedAuthor.getId());
            }

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("Author added successfully.", addedAuthor));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding author: " + e.getMessage(), null));
        }
    }


    // Add new User :FOLLOWS Author
    @PostMapping("/{userId}/follow")
    public ResponseEntity<ResponseWrapper<Integer>> addUserFollow(@PathVariable String userId,
            @RequestParam(name = "authorId", required = true) String authorId) {

        try {
            if (!authService.isLoggedUserOrAdmin(userId)) 
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You are not allowed to follow this author.", null));

            int result = userService.addFollow(userId, authorId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("User-Author relationship added successfully.", result));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding user-author relationship: " + e.getMessage(), null));
        }
    }

    ///////////////////////////
    /// //  CRUD OPERATIONS  //
    ///////////////////////////
    
    // READ User
    @GetMapping("/{id}")
    public ResponseEntity<ResponseWrapper<UserDTO>> getUserById(
        @PathVariable String id) {
        try {
            if (!authService.isLoggedUserOrAdmin(id)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You are not allowed to view this user.", null));
            }
            UserDTO user = userService.getUserById(id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("User details:", user));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error getting user: " + e.getMessage(), null));
        }
    }

    // UPDATE User
    @PutMapping("/{id}")
    public ResponseEntity<ResponseWrapper<UserDTO>> updateUser(@PathVariable String id, @RequestBody UserDTO userDTO) {
        try {
            if (!authService.isLoggedUserOrAdmin(id)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You are not allowed to update this user.", null));
            }
            UserDTO updatedUser = userService.updateUser(id, userDTO);
            return ResponseEntity.ok(new ResponseWrapper<>("User updated successfully.", updatedUser));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error updating user: " + e.getMessage(), null));
        }
    }

    // DELETE User
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseWrapper<Void>> deleteUser(@PathVariable String id) {
        try {
            if (!authService.isLoggedUserOrAdmin(id)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You are not allowed to delete this user.", null));
            }
            userService.deleteUser(id);
            return ResponseEntity.ok(new ResponseWrapper<>("User deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting user: " + e.getMessage(), null));
        }
    }

    // READ :FOLLOWS
    @GetMapping("/{userId}/follow")
    public ResponseEntity<ResponseWrapper<List<EmbeddedAuthorDTO>>> getUserFollowedAuthors(@PathVariable String userId) {
        try {
            if (!authService.isLoggedUserOrAdmin(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You are not allowed to view followed authors for this user.", null));
            }
            List<EmbeddedAuthorDTO> followedAuthors = userService.getFollowedAuthors(userId);
            return ResponseEntity.ok(new ResponseWrapper<>("Followed authors retrieved successfully.", followedAuthors));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error retrieving followed authors: " + e.getMessage(), null));
        }
    }

    // DELETE :FOLLOWS
    @DeleteMapping("/{userId}/follow")
    public ResponseEntity<ResponseWrapper<Void>> deleteUserFollow(@PathVariable String userId,
            @RequestParam(name = "authorId", required = true) String authorId) {
        try {
            if (!authService.isLoggedUserOrAdmin(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You are not allowed to delete this follow relationship.", null));
            }
            userService.deleteFollow(userId, authorId);
            return ResponseEntity.ok(new ResponseWrapper<>("User-Author relationship deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting user-author relationship: " + e.getMessage(), null));
        }
    }

    // POST User->AuthorId->Author (field "authorId" in UserMongo
    @PostMapping("/{userId}/linkAuthor")
    public ResponseEntity<ResponseWrapper<Void>> linkUserToAuthor(@PathVariable String userId,
            @RequestParam(name = "authorId", required = true) String authorId) {
        try {
            if (!authService.isLoggedUserOrAdmin(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You are not allowed to link this user to an author.", null));
            }
            userService.linkUserToAuthor(userId, authorId);
            return ResponseEntity.ok(new ResponseWrapper<>("User linked to author successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error linking user to author: " + e.getMessage(), null));
        }
    }

    // UPDATE User->AuthorId->Author (field "authorId" in UserMongo)
    @PutMapping("/{userId}/linkAuthor")
    public ResponseEntity<ResponseWrapper<Void>> updateUserLinkToAuthor(@PathVariable String userId,
            @RequestParam(name = "authorId", required = true) String authorId) {
        try {
            if (!authService.isLoggedUserOrAdmin(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You are not allowed to update this user link to an author.", null));
            }
            userService.updateLinkToAuthor(userId, authorId);
            return ResponseEntity.ok(new ResponseWrapper<>("User link to author updated successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error updating user link to author: " + e.getMessage(), null));
        }
    }

    // DELETE User->AuthorId->Author (field "authorId" in UserMongo)
    @DeleteMapping("/{userId}/linkAuthor")
    public ResponseEntity<ResponseWrapper<Void>> unlinkUserFromAuthor(@PathVariable String userId) {
        try {
            if (!authService.isLoggedUserOrAdmin(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You are not allowed to unlink this user from an author.", null));
            }
            userService.unlinkUserFromAuthor(userId);
            return ResponseEntity.ok(new ResponseWrapper<>("User unlinked from author successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error unlinking user from author: " + e.getMessage(), null));
        }
    }

    // Paper suggestions
    @GetMapping("{userId}/suggestion/paper")
    public ResponseEntity<ResponseWrapper<Collection<Map<String, Object>>>> suggestPaper(
        @PathVariable String userId,    
        @RequestParam(name = "paper", required = true) String paper
    ) {
        try {
            if (!authService.isLoggedUserOrAdmin(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You are not allowed to see this user's suggestions.", null));
            }
            Collection<Map<String, Object>> a = paperService.suggestPaperPersonalized(paper, userId);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Suggested papers: ", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error computing suggestions: " + e.getMessage(), null));
        }
    }

    // Author suggestions
    @GetMapping("{userId}/suggestion/author")
    public ResponseEntity<ResponseWrapper<Collection<Map<String, Object>>>> suggestAuthor(
        @PathVariable String userId,    
        @RequestParam(name = "author", required = true) String author
    ) {
        try {
            if (!authService.isLoggedUserOrAdmin(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You are not allowed to see this user's suggestions.", null));
            }
            Collection<Map<String, Object>> a = authorService.suggestAuthorPersonalized(author, userId);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Suggested author: ", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error computing suggestions: " + e.getMessage(), null));
        }
    }

    // New papers by followed authors
    @GetMapping("{userId}/news")
    public ResponseEntity<ResponseWrapper<Collection<Map<String, Object>>>> news(
        @PathVariable String userId,    
        @RequestParam(name = "since", required = true) String since
    ) {
        try {
            if (!authService.isLoggedUserOrAdmin(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You are not allowed to see this user's news.", null));
            }
            Collection<Map<String, Object>> a = paperService.news(userId, since);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("New papers: ", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error computing news: " + e.getMessage(), null));
        }
    }
}