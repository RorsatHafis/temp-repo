package com.juwaicambodia.service;

import java.util.List;

import org.springframework.data.domain.Pageable;

import com.juwaicambodia.dto.request.inquiry.FollowUpRequest;
import com.juwaicambodia.dto.request.inquiry.InquiryRequest;
import com.juwaicambodia.dto.request.inquiry.InquiryStatusRequest;
import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.dto.response.inquiry.FollowUpResponse;
import com.juwaicambodia.dto.response.inquiry.InquiryResponse;

public interface InquiryService {

    InquiryResponse createInquiry(InquiryRequest request);

    /** Records a lead submitted by a public visitor against a listing. */
    InquiryResponse createPublicInquiry(Long propertyId, InquiryRequest request);

    InquiryResponse updateInquiry(Long inquiryId, InquiryRequest request);

    InquiryResponse getInquiry(Long inquiryId);

    PageResponse<InquiryResponse> getMyInquiries(Pageable pageable);

    InquiryResponse updateStatus(Long inquiryId, InquiryStatusRequest request);

    void deleteInquiry(Long inquiryId);

    FollowUpResponse addFollowUp(Long inquiryId, FollowUpRequest request);

    List<FollowUpResponse> getFollowUps(Long inquiryId);
    
}
