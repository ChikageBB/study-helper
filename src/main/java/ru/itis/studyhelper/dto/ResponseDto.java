package ru.itis.studyhelper.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.itis.studyhelper.model.Response;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseDto implements Serializable {

    private Long id;
    private String message;
    private LocalDateTime createdAt;
    private Boolean isAccepted;

    private Long responderId;
    private String responderName;

    private Long helpRequestId;

    public static ResponseDto from(Response r) {
        return ResponseDto.builder()
                .id(r.getId())
                .message(r.getMessage())
                .createdAt(r.getCreatedAt())
                .isAccepted(r.getIsAccepted())
                .responderId(r.getResponder() != null ? r.getResponder().getId() : null)
                .responderName(r.getResponder() != null ? r.getResponder().getFullName() : null)
                .helpRequestId(r.getHelpRequest() != null ? r.getHelpRequest().getId() : null)
                .build();
    }
}
