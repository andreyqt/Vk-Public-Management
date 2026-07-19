package holymagic.vkpublicmanagement.validator;

import holymagic.vkpublicmanagement.exception.ParamValidationException;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class HashtagValidator {

    private static final Pattern HASHTAG =
            Pattern.compile("^#[\\p{L}\\p{N}_]+$");

    public void validateHashtag(String hashtag) {
        if (!HASHTAG.matcher(hashtag).matches()) {
            throw new ParamValidationException(
                    "Invalid hashtag format"
            );
        }
    }

}
