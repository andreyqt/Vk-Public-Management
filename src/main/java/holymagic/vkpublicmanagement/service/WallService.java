package holymagic.vkpublicmanagement.service;

import holymagic.vkpublicmanagement.model.wall.Post;
import holymagic.vkpublicmanagement.model.wall.attachment.Attachment;
import holymagic.vkpublicmanagement.model.wall.attachment.Photo;
import holymagic.vkpublicmanagement.model.wall.attachment.PhotoAttachment;
import holymagic.vkpublicmanagement.util.UriManager;
import holymagic.vkpublicmanagement.util.WallCrawler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import static holymagic.vkpublicmanagement.model.ParameterizedTypeReferences.WALL_RESPONSE_REF;

@Slf4j
@Service
@RequiredArgsConstructor
public class WallService {

    @Value("${get_wall_max_count}")
    private int maxCount;
    @Value("${search_wall_max_size}")
    private int maxSize;
    @Value("${get_from_wall_default_offset}")
    private int defaultOffset;

    private final ExchangeService exchangeService;
    private final UriManager uriManager;
    private final WallCrawler wallCrawler;

    public List<Post> getPosts(int count, int offset) {
        URI uri = uriManager.provideGetFromWallUri(count, offset);
        return exchangeService.getData(uri, WALL_RESPONSE_REF).getItems();
    }

    public Integer getNumberOfPosts() {
        URI uri = uriManager.provideGetFromWallUri(1, defaultOffset);
        return exchangeService.getData(uri, WALL_RESPONSE_REF).getCount();
    }

    public Post getPostById(String id) {
        URI uri = uriManager.provideGetByIdUri(id);
        return exchangeService.getData(uri, WALL_RESPONSE_REF).getItems().getFirst();
    }

    public List<Post> searchPosts(String query, int count, int offset) {
        URI uri = uriManager.provideWallSearchUri(query, count, offset);
        return exchangeService.getData(uri, WALL_RESPONSE_REF).getItems();
    }

    public List<Post> searchAllPosts(String query) {
        List<Post> result = new ArrayList<>();
        traversePosts(result::add, query);
        log.info("found total {} posts", result.size());
        return result;
    }

    public Set<Long> getPhotoIds(int count, int offset) {
        Set<Long> photoIds = new LinkedHashSet<>();
        List<Post> posts = getPosts(count, offset);
        for (Post post : posts) {
            extractPhotoIdsFromPost(post, photoIds);
        }
        log.info("got {} photosIds", photoIds.size());
        return photoIds;
    }

    public Set<Long> getAllPhotoIds() {
        Set<Long> photoIds = new LinkedHashSet<>();

        wallCrawler.traverseAll(
                post -> extractPhotoIdsFromPost(post, photoIds),
                defaultOffset,
                this::getPosts
        );

        log.info("got {} photoIds", photoIds.size());
        return photoIds;
    }

    private void extractPhotoIdsFromPost(Post post, Set<Long> photoIds) {
        for (Attachment attachment : post.getAttachments()) {
            if (attachment instanceof PhotoAttachment photoAttachment) {
                Photo photo = photoAttachment.getPhoto();
                photoIds.add(photo.getId());
            }
        }
    }

    public void traversePosts(Consumer<Post> postConsumer, int offset, int count) {
        wallCrawler.traverse(postConsumer, offset, count, this::getPosts);
    }

    public void traversePosts(Consumer<Post> postConsumer) {
        traversePosts(postConsumer, defaultOffset, maxCount);
    }

    public void traversePosts(Consumer<Post> postConsumer, int offset, String query) {
        wallCrawler.traverseAll(postConsumer, offset,
                (count, currentOffset) -> searchPosts(query, count, currentOffset)
                );
    }

    public void traversePosts(Consumer<Post> postConsumer, String query) {
        traversePosts(postConsumer, defaultOffset, query);
    }

}
