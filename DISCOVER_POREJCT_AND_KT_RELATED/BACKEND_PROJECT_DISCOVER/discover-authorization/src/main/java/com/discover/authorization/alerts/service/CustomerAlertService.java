
package com.discover.authorization.alerts.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.discover.authorization.alerts.dto.AlertTriggerRequest;
import com.discover.authorization.alerts.dto.PreferenceRequest;
import com.discover.authorization.alerts.dto.TemplateRequest;
import com.discover.authorization.alerts.entity.AlertChannel;
import com.discover.authorization.alerts.entity.AlertTemplate;
import com.discover.authorization.alerts.entity.CustomerAlertPreference;
import com.discover.authorization.alerts.repository.AlertTemplateRepository;
import com.discover.authorization.alerts.repository.CustomerAlertPreferenceRepository;

import com.discover.authorization.notification.entity.NotificationChannel;
import com.discover.authorization.notification.entity.NotificationRecord;
import com.discover.authorization.notification.entity.NotificationStatus;
import com.discover.authorization.notification.repository.NotificationRecordRepository;

@Service
public class CustomerAlertService {

    private final CustomerAlertPreferenceRepository preferences;
    private final AlertTemplateRepository templates;
    private final NotificationRecordRepository notifications;

    public CustomerAlertService(
            CustomerAlertPreferenceRepository preferences,
            AlertTemplateRepository templates,
            NotificationRecordRepository notifications) {

        this.preferences = preferences;
        this.templates = templates;
        this.notifications = notifications;
    }

    // --------------------------------------------------
    // 1. GET CUSTOMER ALERT PREFERENCES
    // --------------------------------------------------

    @Transactional(readOnly = true)
    public List<CustomerAlertPreference> preferences(String username) {

        return preferences.findByUsernameOrderByEventTypeAsc(username);
    }

    // --------------------------------------------------
    // 2. SAVE CUSTOMER ALERT PREFERENCE
    // --------------------------------------------------

    @Transactional
    public CustomerAlertPreference savePreference(
            String username,
            PreferenceRequest request) {

        AlertChannel channel = parseChannel(
                request.getPreferredChannel()
        );

        CustomerAlertPreference preference =
                preferences.findByUsernameAndEventType(
                        username,
                        request.getEventType()
                ).orElseGet(CustomerAlertPreference::new);

        preference.setUsername(username);
        preference.setEventType(request.getEventType());
        preference.setEnabled(request.isEnabled());
        preference.setPreferredChannel(channel);

        return preferences.save(preference);
    }

    // --------------------------------------------------
    // 3. CREATE OR UPDATE ALERT TEMPLATE
    // --------------------------------------------------

    @Transactional
    public AlertTemplate saveTemplate(TemplateRequest request) {

        AlertChannel channel = parseChannel(request.getChannel());

        AlertTemplate template =
                templates.findByEventTypeAndChannelAndActiveTrue(
                        request.getEventType(),
                        channel
                ).orElseGet(AlertTemplate::new);

        template.setEventType(request.getEventType());
        template.setChannel(channel);
        template.setTitleTemplate(request.getTitleTemplate());
        template.setMessageTemplate(request.getMessageTemplate());
        template.setActive(true);

        return templates.save(template);
    }

    // --------------------------------------------------
    // 4. TRIGGER CUSTOMER ALERT
    // --------------------------------------------------

    @Transactional
    public String trigger(AlertTriggerRequest request, String actor) {

        // Find the recipient's preference for this event.
        CustomerAlertPreference preference =
                preferences.findByUsernameAndEventType(
                        request.getRecipientUsername(),
                        request.getEventType()
                ).orElse(null);

        // If the customer disabled this event, skip the alert.
        if (preference != null && !preference.isEnabled()) {

            return "Alert skipped because the recipient disabled this event";
        }

        // Default channel is IN_APP when no preference exists.
        AlertChannel alertChannel =
                preference == null
                        ? AlertChannel.IN_APP
                        : preference.getPreferredChannel();

        // Find the active template.
        AlertTemplate template =
                templates.findByEventTypeAndChannelAndActiveTrue(
                        request.getEventType(),
                        alertChannel
                ).orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "No active template exists for event and channel"
                        )
                );

        // Replace placeholders with actual values.
        String title = render(
                template.getTitleTemplate(),
                request.getValues()
        );

        String message = render(
                template.getMessageTemplate(),
                request.getValues()
        );

        // Module 24 supports the existing in-app notification channel.
        // EMAIL_SIMULATED is represented in the inbox, not actually emailed.
        NotificationChannel notificationChannel;

        if (alertChannel == AlertChannel.EMAIL_SIMULATED) {

            notificationChannel = NotificationChannel.IN_APP;

            message = "[SIMULATED EMAIL - no email sent] " + message;

        } else {

            notificationChannel = NotificationChannel.IN_APP;
        }

        // Create notification record.
        NotificationRecord notification = new NotificationRecord();

        notification.setRecipientUsername(
                request.getRecipientUsername()
        );

        notification.setEventType(
                request.getEventType()
        );

        notification.setTitle(title);
        notification.setMessage(message);

        notification.setReferenceType(
                request.getReferenceType()
        );

        notification.setReferenceId(
                request.getReferenceId()
        );

        // IMPORTANT: NotificationRecord expects NotificationChannel,
        // not AlertChannel.
        notification.setChannel(notificationChannel);

        notification.setStatus(NotificationStatus.UNREAD);

        notification.setCreatedBy(actor);

        notifications.save(notification);

        return "Alert created for "
                + request.getRecipientUsername()
                + " using template channel "
                + template.getChannel();
    }

    // --------------------------------------------------
    // 5. PARSE ALERT CHANNEL
    // --------------------------------------------------

    private AlertChannel parseChannel(String value) {

        if (value == null || value.trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Channel is required"
            );
        }

        try {

            return AlertChannel.valueOf(
                    value.trim().toUpperCase()
            );

        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "channel must be IN_APP or EMAIL_SIMULATED"
            );
        }
    }

    // --------------------------------------------------
    // 6. RENDER TEMPLATE PLACEHOLDERS
    // --------------------------------------------------

    private String render(
            String template,
            Map<String, String> values) {

        String result = template;

        if (values != null) {

            for (Map.Entry<String, String> entry : values.entrySet()) {

                String key = entry.getKey();
                String value = entry.getValue();

                if (key != null && value != null) {

                    result = result.replace(
                            "{{" + key + "}}",
                            value
                    );
                }
            }
        }

        return result;
    }
}
