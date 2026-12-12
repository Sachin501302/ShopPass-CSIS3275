package com.shoppass.service;

import com.shoppass.model.Notice;
import com.shoppass.model.UserAccount;
import com.shoppass.repo.NoticeRepository;
import com.shoppass.web.ApiException;
import com.shoppass.web.dto.Dtos.NoticeDto;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class NoticeService {

    private final NoticeRepository notices;

    public NoticeService(NoticeRepository notices) {
        this.notices = notices;
    }

    @Transactional
    public void notify(UserAccount member, String message) {
        Notice notice = new Notice();
        notice.setMember(member);
        notice.setMessage(message);
        notices.save(notice);
    }

    @Transactional(readOnly = true)
    public List<NoticeDto> listFor(Long memberId) {
        return notices.findByMemberIdOrderByCreatedAtDesc(memberId).stream().map(NoticeDto::from).toList();
    }

    @Transactional
    public NoticeDto markRead(Long noticeId, Long memberId) {
        Notice notice = notices.findById(noticeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Notice not found."));
        if (!notice.getMember().getId().equals(memberId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "That notice is not yours.");
        }
        notice.setReadFlag(true);
        return NoticeDto.from(notice);
    }

    public long unreadCount(Long memberId) {
        return notices.countByMemberIdAndReadFlagFalse(memberId);
    }
}
