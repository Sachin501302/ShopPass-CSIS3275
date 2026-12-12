package com.shoppass.web;

import com.shoppass.model.UserAccount;
import com.shoppass.security.AuthSupport;
import com.shoppass.service.NoticeService;
import com.shoppass.web.dto.Dtos.NoticeDto;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {

    private final NoticeService noticeService;
    private final AuthSupport auth;

    public NoticeController(NoticeService noticeService, AuthSupport auth) {
        this.noticeService = noticeService;
        this.auth = auth;
    }

    @GetMapping
    public List<NoticeDto> list() {
        UserAccount user = auth.requireUser();
        return noticeService.listFor(user.getId());
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unread() {
        UserAccount user = auth.requireUser();
        return Map.of("count", noticeService.unreadCount(user.getId()));
    }

    @PostMapping("/{id}/read")
    public NoticeDto markRead(@PathVariable Long id) {
        UserAccount user = auth.requireUser();
        return noticeService.markRead(id, user.getId());
    }
}
