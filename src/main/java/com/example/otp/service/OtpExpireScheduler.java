package com.example.otp.service;

import com.example.otp.dao.OtpCodeDao;
import com.example.otp.model.OtpCode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class OtpExpireScheduler {
    private static final Logger logger = LogManager.getLogger(OtpExpireScheduler.class);
    private final OtpCodeDao otpCodeDao;

    public OtpExpireScheduler(OtpCodeDao dao) {
        this.otpCodeDao = dao;
    }

    public void start(long intervalSec) {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            try {
                List<OtpCode> expired = otpCodeDao.findAllExpired(Instant.now());
                for (OtpCode oc : expired) {
                    otpCodeDao.updateStatus(oc.getId(), OtpCode.Status.EXPIRED);
                    logger.info("OTP id={} marked as EXPIRED", oc.getId());
                }
            } catch (Exception e) {
                logger.error("Expired OTP sheduler error", e);
            }
        }, 0, intervalSec, TimeUnit.SECONDS);
    }
}