package holymagic.vkpublicmanagement.controller;

import holymagic.vkpublicmanagement.service.HashtagService;
import holymagic.vkpublicmanagement.validator.HashtagValidator;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/hashtags")
@RequiredArgsConstructor
public class HashtagController {

    private final HashtagService hashtagService;
    private final HashtagValidator hashtagValidator;

    @GetMapping("/associated")
    public ResponseEntity<List<String>> getAssociatedTags(
            @RequestParam String hashtag
    ) {
        hashtagValidator.validateHashtag(hashtag);
        return ResponseEntity.ok(hashtagService.getAssociatedHashtags(hashtag));
    }

}
