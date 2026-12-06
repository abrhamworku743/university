package com.bahrdar_university.incident_reporting_system.business.service.interfaces;

import com.bahrdar_university.incident_reporting_system.business.dto.IncidentCollaborationDtos.*;
import com.bahrdar_university.incident_reporting_system.security.UserPrincipal;

import java.util.List;
import java.util.UUID;

public interface IIncidentCollaborationService {

    // Comments
    List<CommentDto> listComments(UserPrincipal principal, UUID incidentId);
    CommentDto addComment(UserPrincipal principal, UUID incidentId, CommentRequest request);
    CommentDto editComment(UserPrincipal principal, UUID incidentId, UUID commentId, CommentRequest request);
    void deleteComment(UserPrincipal principal, UUID incidentId, UUID commentId);

    // Evidence Notes
    List<EvidenceNoteDto> listEvidence(UserPrincipal principal, UUID incidentId);
    EvidenceNoteDto addEvidence(UserPrincipal principal, UUID incidentId, EvidenceNoteRequest request);
    EvidenceNoteDto verifyEvidence(UserPrincipal principal, UUID incidentId, UUID evidenceId);

    // Escalations
    List<EscalationDto> listEscalations(UserPrincipal principal, UUID incidentId);
    EscalationDto escalate(UserPrincipal principal, UUID incidentId, EscalationRequest request);
    EscalationDto acknowledgeEscalation(UserPrincipal principal, UUID incidentId, UUID escalationId);

    // Feedback
    FeedbackDto getFeedback(UserPrincipal principal, UUID incidentId);
    FeedbackDto submitFeedback(UserPrincipal principal, UUID incidentId, FeedbackRequest request);

    // Witnesses
    List<WitnessDto> listWitnesses(UserPrincipal principal, UUID incidentId);
    WitnessDto addWitness(UserPrincipal principal, UUID incidentId, WitnessRequest request);
    WitnessDto updateWitness(UserPrincipal principal, UUID incidentId, UUID witnessId, WitnessRequest request);
}
