package com.juwaicambodia.controller.v1;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.juwaicambodia.dto.request.inquiry.FollowUpRequest;
import com.juwaicambodia.dto.request.inquiry.InquiryRequest;
import com.juwaicambodia.dto.request.inquiry.InquiryStatusRequest;
import com.juwaicambodia.dto.response.common.ApiResponse;
import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.dto.response.inquiry.FollowUpResponse;
import com.juwaicambodia.dto.response.inquiry.InquiryResponse;
import com.juwaicambodia.service.InquiryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/inquiries")
@RequiredArgsConstructor
public class InquiryController {

    private final InquiryService inquiryService;
 
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<InquiryResponse>>> getMyInquiries(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {

        return ResponseEntity.ok(ApiResponse.ok(inquiryService.getMyInquiries(pageable)));

    }
 
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InquiryResponse>> getInquiry(@PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.ok(inquiryService.getInquiry(id)));

    }
 
    @PostMapping
    public ResponseEntity<ApiResponse<InquiryResponse>> createInquiry(
            @Valid @RequestBody InquiryRequest request) {

        InquiryResponse response = inquiryService.createInquiry(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Inquiry created. Matching is in progress.", response));

    }
 
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<InquiryResponse>> updateInquiry(
            @PathVariable Long id,
            @Valid @RequestBody InquiryRequest request) {

        return ResponseEntity.ok(ApiResponse.ok(
                inquiryService.updateInquiry(id, request), "Inquiry updated."));

    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<InquiryResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody InquiryStatusRequest request) {

        return ResponseEntity.ok(ApiResponse.ok(
                inquiryService.updateStatus(id, request),
                "Status updated to " + request.getStatus().getDisplayName()));

    }
 
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteInquiry(@PathVariable Long id) {

        inquiryService.deleteInquiry(id);


        return ResponseEntity.ok(ApiResponse.message("Inquiry removed."));

    }

    @GetMapping("/{id}/followups")
    public ResponseEntity<ApiResponse<List<FollowUpResponse>>> getFollowUps(@PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.ok(inquiryService.getFollowUps(id)));

    }
 
    @PostMapping("/{id}/followups")
    public ResponseEntity<ApiResponse<FollowUpResponse>> addFollowUp(
            @PathVariable Long id,
            @Valid @RequestBody FollowUpRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Follow-up recorded.",
                        inquiryService.addFollowUp(id, request)));
                        
    }
    
}
