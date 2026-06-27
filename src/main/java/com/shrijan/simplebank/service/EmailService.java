package com.shrijan.simplebank.service;

import com.shrijan.simplebank.dto.EmailDetails;

public interface EmailService {

    void sendEmailAlerts(EmailDetails emailDetails);

    void  sendEmailWithAttachment(EmailDetails emailDetails);

}
