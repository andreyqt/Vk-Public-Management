package holymagic.vkpublicmanagement.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class HashtagService {

    private final WallService wallService;
    private static final Pattern HASHTAG_PATTERN = Pattern.compile("#[\\p{L}\\p{N}_]+");

    public List<String> getAssociatedHashtags(String hashtag) {
        Set<String> hashtags = new HashSet<>();
        wallService.traversePosts(post ->
                        hashtags.addAll(extract(post.getText())),
                hashtag);
        return new ArrayList<>(hashtags);
    }

    public Set<String> extract(String text) {
        Set<String> hashtags = new HashSet<>();
        Matcher matcher = HASHTAG_PATTERN.matcher(text);
        while (matcher.find()) {
            hashtags.add(matcher.group().toLowerCase(Locale.ROOT));
        }
        return hashtags;
    }

}
