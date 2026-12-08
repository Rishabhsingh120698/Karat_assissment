package com.discover.authorization.notification.service;

import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.discover.authorization.notification.dto.*;
import com.discover.authorization.notification.entity.*;
import com.discover.authorization.notification.repository.*;

@Service
public class NotificationService {
 private final NotificationRecordRepository notifications;
 private final NotificationEventLogRepository events;
 public NotificationService(NotificationRecordRepository notifications,NotificationEventLogRepository events){this.notifications=notifications;this.events=events;}

 @Transactional
 public NotificationResponse publish(PublishNotificationRequest r,String actor){
  NotificationChannel channel;
  try{channel=NotificationChannel.valueOf(r.getChannel()==null?"IN_APP":r.getChannel().trim().toUpperCase());}
  catch(IllegalArgumentException ex){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"channel must be IN_APP or EMAIL_SIMULATED");}
  NotificationEventLog event=new NotificationEventLog();event.setEventType(r.getEventType());event.setSourceType(r.getReferenceType());event.setSourceId(r.getReferenceId());event.setPayloadSummary(r.getTitle()+" | "+r.getMessage());event.setPublishedBy(actor);events.save(event);
  NotificationRecord n=new NotificationRecord();n.setRecipientUsername(r.getRecipientUsername());n.setEventType(r.getEventType());n.setTitle(r.getTitle());n.setMessage(r.getMessage());n.setReferenceType(r.getReferenceType());n.setReferenceId(r.getReferenceId());n.setChannel(channel);n.setCreatedBy(actor);
  return new NotificationResponse(notifications.save(n));
 }
 @Transactional(readOnly=true)
 public Page<NotificationResponse> inbox(String username,NotificationStatus status,Pageable p){
  Page<NotificationRecord> page=status==null?notifications.findByRecipientUsernameOrderByCreatedAtDesc(username,p):notifications.findByRecipientUsernameAndStatusOrderByCreatedAtDesc(username,status,p);
  return page.map(NotificationResponse::new);
 }
 @Transactional(readOnly=true)
 public long unreadCount(String username){return notifications.countByRecipientUsernameAndStatus(username,NotificationStatus.UNREAD);}
 @Transactional
 public NotificationResponse markRead(Long id,String username){
  NotificationRecord n=notifications.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Notification not found"));
  if(!n.getRecipientUsername().equals(username))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Notification not found");
  if(n.getStatus()!=NotificationStatus.READ){n.setStatus(NotificationStatus.READ);n.setReadAt(LocalDateTime.now());}
  return new NotificationResponse(notifications.save(n));
 }
 @Transactional(readOnly=true)
 public Page<NotificationEventResponse> events(Pageable p){return events.findAllByOrderByCreatedAtDesc(p).map(NotificationEventResponse::new);}
}
