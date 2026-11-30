package com.muratdelen.nextlog.incident;

import com.muratdelen.nextlog.common.SensitiveDataMasker;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class DeveloperIncidentService {
    private final DeveloperIncidentRepository incidentRepository;
    private final DeveloperIncidentReadRepository readRepository;
    private final DeveloperIncidentActionRepository actionRepository;
    private final SensitiveDataMasker masker;
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public DeveloperIncidentService(DeveloperIncidentRepository incidentRepository,
                                    DeveloperIncidentReadRepository readRepository,
                                    DeveloperIncidentActionRepository actionRepository,
                                    SensitiveDataMasker masker) {
        this.incidentRepository = incidentRepository;
        this.readRepository = readRepository;
        this.actionRepository = actionRepository;
        this.masker = masker;
    }

    @Transactional
    public DeveloperIncident create(IncidentCreateRequest request) {
        DeveloperIncident incident = new DeveloperIncident();
        incident.setIncidentTime(request.incidentTime() == null ? Instant.now() : request.incidentTime());
        incident.setModule(request.module());
        incident.setEnvironment(request.environment());
        incident.setSeverity(request.normalizedSeverity());
        incident.setTitle(masker.mask(request.title()));
        incident.setMessage(masker.mask(request.message()));
        incident.setExceptionClass(request.normalizedExceptionClass());
        incident.setStackTrace(masker.mask(request.stackTrace()));
        incident.setEndpoint(request.normalizedEndpoint());
        incident.setHttpMethod(request.httpMethod());
        incident.setHttpStatus(request.normalizedHttpStatus());
        incident.setRequestId(request.requestId());
        incident.setCorrelationId(request.normalizedCorrelationId());
        incident.setUserId(request.userId());
        incident.setUsername(request.username());
        incident.setIpAddress(request.ipAddress());
        incident.setUserAgent(masker.mask(request.userAgent()));
        incident.setMetadataJson(masker.mask(request.normalizedMetadata()));
        DeveloperIncident saved = incidentRepository.save(incident);
        saveAction(saved, IncidentActionType.CREATED, null, null, "Incident oluşturuldu", saved.getCreatedAt());
        publish(saved);
        return saved;
    }

    @Transactional
    public DeveloperIncident markRead(Long id, IncidentReadRequest request) {
        DeveloperIncident incident = findIncident(id);
        Instant now = Instant.now();
        if (incident.getFirstReadAt() == null) {
            incident.setFirstReadByUserId(request.readByUserId());
            incident.setFirstReadByUsername(request.readByUsername());
            incident.setFirstReadAt(now);
        }
        if (incident.getStatus() == IncidentStatus.OPEN) incident.setStatus(IncidentStatus.READ);
        DeveloperIncidentRead read = new DeveloperIncidentRead();
        read.setIncident(incident);
        read.setReadByUserId(request.readByUserId());
        readRepository.save(read);
        saveAction(incident, IncidentActionType.READ, request.readByUserId(), request.readByUsername(),
                "Hata okundu olarak işaretlendi", now);
        return incident;
    }

    @Transactional
    public DeveloperIncidentAction addAction(Long id, IncidentActionRequest request) {
        DeveloperIncident incident = findIncident(id);
        IncidentActionType type = IncidentActionType.valueOf(request.actionType().toUpperCase());
        if (type == IncidentActionType.FIX_STARTED
                && (incident.getStatus() == IncidentStatus.OPEN || incident.getStatus() == IncidentStatus.READ)) {
            incident.setStatus(IncidentStatus.IN_PROGRESS);
        } else if (type == IncidentActionType.FIX_APPLIED) {
            incident.setStatus(IncidentStatus.FIXED);
        }
        return saveAction(incident, type, request.actionByUserId(), request.actionByUsername(),
                masker.mask(request.description()), request.actionAt() == null ? Instant.now() : request.actionAt());
    }

    @Transactional
    public DeveloperIncident resolve(Long id, IncidentResolveRequest request) {
        DeveloperIncident incident = findIncident(id);
        Instant when = request.resolvedAt() == null ? Instant.now() : request.resolvedAt();
        incident.setStatus(IncidentStatus.RESOLVED);
        incident.setResolvedByUserId(request.resolvedByUserId());
        incident.setResolvedByUsername(request.resolvedByUsername());
        incident.setResolvedAt(when);
        incident.setResolutionNote(masker.mask(request.resolutionDescription()));
        saveAction(incident, IncidentActionType.RESOLVED, request.resolvedByUserId(),
                request.resolvedByUsername(), incident.getResolutionNote(), when);
        return incident;
    }

    @Transactional
    public DeveloperIncident transition(Long id, IncidentStatus target, IncidentTransitionRequest request) {
        DeveloperIncident incident = findIncident(id);
        validateTransition(incident.getStatus(), target);
        incident.setStatus(target);
        if (target == IncidentStatus.REOPENED) {
            incident.setResolvedByUserId(null);
            incident.setResolvedByUsername(null);
            incident.setResolvedAt(null);
            incident.setResolutionNote(null);
        }
        IncidentActionType action = target == IncidentStatus.IGNORED
                ? IncidentActionType.IGNORED : target == IncidentStatus.REOPENED
                ? IncidentActionType.REOPENED : IncidentActionType.FIX_STARTED;
        saveAction(incident, action, request.actionByUserId(), request.actionByUsername(),
                masker.mask(request.description()), Instant.now());
        return incident;
    }

    public DeveloperIncident findIncident(Long id) {
        return incidentRepository.findById(id).orElseThrow(() -> new IncidentNotFoundException(id));
    }

    public List<DeveloperIncidentAction> actions(Long id) {
        findIncident(id);
        return actionRepository.findForIncident(id);
    }

    public SseEmitter liveStream() {
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(error -> emitters.remove(emitter));
        try {
            emitter.send(SseEmitter.event().name("connected").data("NextLog canlı akışı bağlandı"));
        } catch (IOException ex) {
            emitter.complete();
        }
        return emitter;
    }

    private void publish(DeveloperIncident incident) {
        emitters.removeIf(emitter -> {
            try {
                emitter.send(SseEmitter.event().name("developer-incident").id(String.valueOf(incident.getId()))
                        .data(incident));
                return false;
            } catch (IOException | IllegalStateException ex) {
                emitter.complete();
                return true;
            }
        });
    }

    private DeveloperIncidentAction saveAction(DeveloperIncident incident, IncidentActionType type,
                                               String userId, String username, String description, Instant at) {
        DeveloperIncidentAction action = new DeveloperIncidentAction();
        action.setIncident(incident);
        action.setActionType(type);
        action.setActionByUserId(userId);
        action.setActionByUsername(username);
        action.setDescription(description);
        action.setCreatedAt(at);
        return actionRepository.save(action);
    }

    private void validateTransition(IncidentStatus current, IncidentStatus target) {
        boolean allowed = target == IncidentStatus.IN_PROGRESS
                ? current == IncidentStatus.OPEN || current == IncidentStatus.READ || current == IncidentStatus.REOPENED
                : target == IncidentStatus.IGNORED
                ? current != IncidentStatus.RESOLVED
                : target == IncidentStatus.REOPENED
                && (current == IncidentStatus.RESOLVED || current == IncidentStatus.IGNORED);
        if (!allowed) throw new IllegalStateException("Incident cannot transition from " + current + " to " + target);
    }
}
