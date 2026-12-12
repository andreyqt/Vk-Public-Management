package holymagic.vkpublicmanagement.util;

import holymagic.vkpublicmanagement.model.wall.Post;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;

@Slf4j
@Service
@RequiredArgsConstructor
public class WallIterator {

    @Value("${get_wall_max_count}")
    private int maxCount;

    private void traverse(Consumer<Post> postConsumer, int offset, int count,
                          BiFunction<Integer, Integer, List<Post>> pageFetcher) {
        int processed = 0;
        while (processed < count) {

            int requestCount = Math.min(maxCount, count - processed);
            List<Post> posts = pageFetcher.apply(requestCount, offset);

            if (posts.isEmpty()) {
                break;
            }

            posts.forEach(postConsumer);
            processed += posts.size();

            if (posts.size() < requestCount) {
                break;
            }
        }
    }

    private void traverseAll(Consumer<Post> postConsumer, int offset,
                             BiFunction<Integer, Integer, List<Post>> pageFetcher) {
        List<Post> posts;
        do {
            posts = pageFetcher.apply(maxCount, offset);
            posts.forEach(postConsumer);
            offset += posts.size();
            log.info("traversed {} posts", posts.size());
        } while (posts.size() == maxCount);
    }

}
