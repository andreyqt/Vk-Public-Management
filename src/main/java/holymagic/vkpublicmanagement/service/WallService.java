package holymagic.vkpublicmanagement.service;

import holymagic.vkpublicmanagement.mapper.PostMapper;
import holymagic.vkpublicmanagement.model.wall.Post;
import holymagic.vkpublicmanagement.model.wall.attachment.Attachment;
import holymagic.vkpublicmanagement.model.wall.attachment.Photo;
import holymagic.vkpublicmanagement.model.wall.attachment.PhotoAttachment;
import holymagic.vkpublicmanagement.util.UriManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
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
    private final PostMapper postMapper;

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

    public Map<Long, String> getPostsWithNoLikes(int count, int offset) {
        Map<Long, String> result = new HashMap<>();
        List<Post> response = getPosts(maxCount, offset);
        extractPostsWithNoLikes(response, result);
        while (result.size() < count || response.size() < maxCount) {
            offset += 100;
            response = getPosts(maxCount, offset);
            extractPostsWithNoLikes(response, result);
        }
        return result;
    }

    public Set<Long> getPhotoIds(int count, int offset) {
        Set<Long> photoIds = new LinkedHashSet<>();
        List<Post> posts = getPosts(count, offset);
        extractPhotoIdsFromPosts(posts, photoIds);
        log.info("got {} photosIds", photoIds.size());
        return photoIds;
    }

    public Set<Long> getAllPhotoIds() {
        int offset = defaultOffset;
        Set<Long> photoIds = getPhotoIds(maxCount, offset);
        int size = photoIds.size();
        offset += maxCount;
        while (size >= maxCount / 2) {
            Set<Long> newPhotoIds = getPhotoIds(maxCount, offset);
            photoIds.addAll(newPhotoIds);
            offset += maxCount;
            size = newPhotoIds.size();
            log.info("current size is {} and offset is {}", photoIds.size(), offset);
        }
        log.info("got {} photoIds", photoIds.size());
        return photoIds;
    }

    private void extractPostsWithNoLikes(List<Post> posts, Map<Long, String> result) {
        for (Post post : posts) {
            if (post.getLikes().getCount() == 0) {
                result.put(post.getId(), post.getText());
            }
        }
        log.info("extracted post ids, current size is {}", result.size());
    }

    private void extractPhotoIdsFromPosts(List<Post> posts, Set<Long> photoIds) {
        for (Post post : posts) {
            List<Attachment> attachments = post.getAttachments();
            for (Attachment attachment : attachments) {
                if (attachment instanceof PhotoAttachment photoAttachment) {
                    Photo photo = photoAttachment.getPhoto();
                    photoIds.add(photo.getId());
                }
            }
        }
    }

    public void traversePosts(Consumer<Post> postConsumer, int offset, int count) {
        int processed = 0;
        while (processed < count) {
            int requestCount = Math.min(maxCount, count - processed);
            List<Post> posts = getPosts(requestCount, offset);
            if (posts.isEmpty()) {
                break;
            }
            posts.forEach(postConsumer);
            processed += posts.size();
            offset += posts.size();
            if (posts.size() < requestCount) {
                break;
            }
        }
    }

    public void traversePosts(Consumer<Post> postConsumer) {
        traversePosts(postConsumer, defaultOffset, maxCount);
    }

    public void traversePosts(Consumer<Post> postConsumer, int offset, String query) {
        List<Post> posts;
        do {
            posts = searchPosts(query, maxCount, offset);
            posts.forEach(postConsumer);
            offset += maxCount;
            log.info("found {} posts", posts.size());
        } while (posts.size() == maxCount);
    }

    public void traversePosts(Consumer<Post> postConsumer, String query) {
        traversePosts(postConsumer, defaultOffset, query);
    }

}
