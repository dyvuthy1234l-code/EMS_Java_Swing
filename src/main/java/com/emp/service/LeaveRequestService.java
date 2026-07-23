package com.emp.service;

import com.emp.dao.LeaveRequestDAO;
import com.emp.model.LeaveRequest;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import com.emp.util.SecurityUtil;

public class LeaveRequestService {
    private static final CopyOnWriteArrayList<Runnable> CHANGE_LISTENERS = new CopyOnWriteArrayList<>();
    private LeaveRequestDAO leaveRequestDAO = new LeaveRequestDAO();

    public static void addChangeListener(Runnable listener) {
        if (listener != null) {
            CHANGE_LISTENERS.addIfAbsent(listener);
        }
    }

    public static void removeChangeListener(Runnable listener) {
        CHANGE_LISTENERS.remove(listener);
    }

    private void notifyChanged() {
        for (Runnable listener : CHANGE_LISTENERS) {
            listener.run();
        }
    }

    public List<LeaveRequest> getAllLeaveRequests() {
        return leaveRequestDAO.findAll();
    }

    public List<LeaveRequest> getPendingLeaveRequests() {
        return leaveRequestDAO.findByStatus("PENDING");
    }

    public LeaveRequest getLeaveRequestById(int id) {
        return leaveRequestDAO.findById(id);
    }

    public boolean saveLeaveRequest(LeaveRequest leaveRequest) {
        boolean success = leaveRequestDAO.save(leaveRequest);
        if (success) {
            notifyChanged();
        }
        return success;
    }

    public boolean updateLeaveRequest(LeaveRequest leaveRequest) {
        SecurityUtil.requireAdmin();
        boolean success = leaveRequestDAO.update(leaveRequest);
        if (success) {
            notifyChanged();
        }
        return success;
    }

    public boolean deleteLeaveRequest(int id) {
        SecurityUtil.requireAdmin();
        boolean success = leaveRequestDAO.delete(id);
        if (success) {
            notifyChanged();
        }
        return success;
    }

    public boolean approveLeaveRequest(int id) {
        SecurityUtil.requireAdmin();
        boolean success = leaveRequestDAO.approve(id);
        if (success) {
            notifyChanged();
        }
        return success;
    }

    public boolean rejectLeaveRequest(int id) {
        SecurityUtil.requireAdmin();
        boolean success = leaveRequestDAO.reject(id);
        if (success) {
            notifyChanged();
        }
        return success;
    }

    public int countPendingLeaveRequests() {
        return leaveRequestDAO.countPending();
    }
}
