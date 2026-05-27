package com.infiniteops.release.service;

import com.infiniteops.release.dto.*;
import java.util.List;
import java.util.UUID;

/**
 * Service managing the release lifecycle, approval workflows, and state machines.
 */
public interface ReleaseService {

    /**
     * Creates a new software release version in DRAFT state.
     *
     * @param request the release specifications
     * @param creator the username of the user creating the release
     * @return the created release details
     */
    ReleaseResponse createRelease(ReleaseRequest request, String creator);

    /**
     * Retrieves all release records in the system.
     *
     * @return list of all releases
     */
    List<ReleaseResponse> getAllReleases();

    /**
     * Retrieves a specific release by its unique ID.
     *
     * @param id the release UUID
     * @return the release details
     */
    ReleaseResponse getReleaseById(UUID id);

    /**
     * Modifies a release details if it is still in DRAFT or READY state.
     *
     * @param id the release UUID
     * @param request the updated specifications
     * @return the updated release details
     */
    ReleaseResponse updateRelease(UUID id, ReleaseRequest request);

    /**
     * Submits a release from DRAFT to READY state, signaling it is complete and waiting for approval.
     *
     * @param id the release UUID
     * @param user the username of the developer submitting
     * @return the submitted release details
     */
    ReleaseResponse submitRelease(UUID id, String user);

    /**
     * Approves a release and triggers the 'release-approved' Kafka event.
     *
     * @param id the release UUID
     * @param approver the username/email of the authorized approver
     * @return the approved release details
     */
    ReleaseResponse approveRelease(UUID id, String approver);

    /**
     * Updates the status of a release. Primarily invoked by downstream deployment-service orchestrators.
     *
     * @param id the release UUID
     * @param request the status update specifications
     * @param operator the service or system operator triggering the change
     * @return the updated release details
     */
    ReleaseResponse updateReleaseStatus(UUID id, ReleaseStatusUpdateRequest request, String operator);
}
