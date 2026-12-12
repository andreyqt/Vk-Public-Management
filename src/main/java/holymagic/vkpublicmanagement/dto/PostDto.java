package holymagic.vkpublicmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PostDto {
    private long id;
    private long date;
    private int comments;
    private int likes;
    private int views;
    private int reposts;
    private int attachments;
}
