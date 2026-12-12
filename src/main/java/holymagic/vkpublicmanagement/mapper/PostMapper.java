package holymagic.vkpublicmanagement.mapper;

import holymagic.vkpublicmanagement.dto.PostDto;
import holymagic.vkpublicmanagement.model.wall.Comment;
import holymagic.vkpublicmanagement.model.wall.Like;
import holymagic.vkpublicmanagement.model.wall.Post;
import holymagic.vkpublicmanagement.model.wall.Repost;
import holymagic.vkpublicmanagement.model.wall.View;
import holymagic.vkpublicmanagement.model.wall.attachment.Attachment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PostMapper {

    @Mappings({
            @Mapping(source = "comments", target = "comments", qualifiedByName = "mapCommentsToCnt"),
            @Mapping(source = "likes", target = "likes", qualifiedByName = "mapLikesToCnt"),
            @Mapping(source = "views", target = "views", qualifiedByName = "mapViewsToCnt"),
            @Mapping(source = "reposts", target = "reposts", qualifiedByName = "mapRepostsToCnt"),
            @Mapping(source = "attachments", target = "attachments", qualifiedByName = "mapAttachmentsToCnt")
    })
    PostDto toDto(Post post);

    @Named("mapCommentsToCnt")
    default Integer mapCommentsToCnt(Comment comments) {
        return comments.getCount();
    }

    @Named("mapLikesToCnt")
    default Integer mapLikesToCnt(Like likes) {
        return likes.getCount();
    }

    @Named("mapViewsToCnt")
    default Integer mapViewsToCnt(View views) {
        return views.getCount();
    }

    @Named("mapRepostsToCnt")
    default Integer mapRepostsToCnt(Repost reposts) {
        return reposts.getCount();
    }

    @Named("mapAttachmentsToCnt")
    default Integer mapAttachmentsToCnt(List<Attachment> attachments) {
        return attachments.size();
    }

}
