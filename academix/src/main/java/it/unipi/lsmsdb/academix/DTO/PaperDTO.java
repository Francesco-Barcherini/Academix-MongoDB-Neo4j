package it.unipi.lsmsdb.academix.DTO;

public class PaperDTO extends BaseDTO {
    private String id;
    private String title;

    @Override
    public String toString() {
        return "PaperDTO{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                '}';
    }

    

}
