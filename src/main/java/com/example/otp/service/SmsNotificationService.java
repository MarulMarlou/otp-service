package com.example.otp.service;

import com.example.otp.config.AppConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.smpp.pdu.BindResponse;
import org.smpp.pdu.BindTransmitter;
import org.smpp.pdu.SubmitSM;
import org.smpp.pdu.SubmitSMResp;
import org.smpp.Session;
import org.smpp.TCPIPConnection;
import org.smpp.pdu.ValueNotSetException;
import org.smpp.TimeoutException;
import org.smpp.pdu.PDUException;
import org.smpp.WrongSessionStateException;

import java.io.IOException;

public class SmsNotificationService implements NotificationService {
    private static final Logger logger = LogManager.getLogger(SmsNotificationService.class);

    private final String host = AppConfig.get("smpp.host");
    private final int port = Integer.parseInt(AppConfig.get("smpp.port"));
    private final String systemId = AppConfig.get("smpp.system_id");
    private final String password = AppConfig.get("smpp.password");
    private final String systemType = AppConfig.get("smpp.system_type");
    private final String sourceAddr = AppConfig.get("smpp.source_addr");

    @Override
    public void sendCode(String destination, String code) {
        TCPIPConnection connection = null;
        Session session = null;

        try {
            connection = new TCPIPConnection(host, port);
            session = new Session(connection);

            BindTransmitter bindRequest = new BindTransmitter();
            bindRequest.setSystemId(systemId);
            bindRequest.setPassword(password);
            bindRequest.setSystemType(systemType);
            bindRequest.setInterfaceVersion((byte) 0x34); // SMPP v3.4
            bindRequest.setAddressRange(sourceAddr);

            BindResponse bindResp = session.bind(bindRequest);
            if (bindResp.getCommandStatus() != 0) {
                throw new RuntimeException("SMPP Bind failed with status " + bindResp.getCommandStatus());
            }

            SubmitSM submit = new SubmitSM();
            submit.setSourceAddr(sourceAddr);
            submit.setDestAddr(destination);
            submit.setShortMessage("Your OTP code: " + code);

            SubmitSMResp resp = session.submit(submit);
            if (resp.getCommandStatus() == 0) {
                logger.info("SMS sent to {}: {}", destination, code);
            } else {
                logger.error("Failed to send SMS, status {}", resp.getCommandStatus());
                throw new RuntimeException("SMS send failed with status: " + resp.getCommandStatus());
            }

        } catch (ValueNotSetException e) {
            logger.error("SMPP Value not set: {}", e.getMessage());
            throw new RuntimeException("SMS sending error: " + e.getMessage(), e);
        } catch (TimeoutException e) {
            logger.error("SMPP Timeout: {}", e.getMessage());
            throw new RuntimeException("SMS sending timeout: " + e.getMessage(), e);
        } catch (PDUException e) {
            logger.error("SMPP PDU error: {}", e.getMessage());
            throw new RuntimeException("SMS PDU error: " + e.getMessage(), e);
        } catch (WrongSessionStateException e) {
            logger.error("SMPP Wrong session state: {}", e.getMessage());
            throw new RuntimeException("SMS session error: " + e.getMessage(), e);
        } catch (IOException e) {
            logger.error("SMPP IO error: {}", e.getMessage());
            throw new RuntimeException("SMS IO error: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected SMS error: {}", e.getMessage());
            throw new RuntimeException("Unexpected SMS error: " + e.getMessage(), e);
        } finally {
            // 5. Освобождение ресурсов
            if (session != null) {
                try {
                    session.unbind();
                } catch (ValueNotSetException e) {
                    logger.warn("ValueNotSetException during session unbind: {}", e.getMessage());
                } catch (TimeoutException e) {
                    logger.warn("TimeoutException during session unbind: {}", e.getMessage());
                } catch (PDUException e) {
                    logger.warn("PDUException during session unbind: {}", e.getMessage());
                } catch (WrongSessionStateException e) {
                    logger.warn("WrongSessionStateException during session unbind: {}", e.getMessage());
                } catch (IOException e) {
                    logger.warn("IOException during session unbind: {}", e.getMessage());
                }
            }
            if (connection != null) {
                try {
                    connection.close();
                } catch (IOException e) {
                    logger.warn("Error during connection close: {}", e.getMessage());
                }
            }
        }
    }
}
