package com.emp.service;

import com.emp.dao.LeaveRequestDAO;
import com.emp.model.LeaveRequest;

import java.util.List;

public class LeaveRequestService {
    private LeaveRequestDAO leaveRequestDAO = new LeaveRequestDAO();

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
        return leaveRequestDAO.save(leaveRequest);
    }

    public boolean updateLeaveRequest(LeaveRequest leaveRequest) {
        return leaveRequestDAO.update(leaveRequest);
    }

    public boolean deleteLeaveRequest(int id) {
        return leaveRequestDAO.delete(id);
    }

    public boolean approveLeaveRequest(int id) {
        return leaveRequestDAO.approve(id);
    }

    public boolean rejectLeaveRequest(int id) {
        return leaveRequestDAO.reject(id);
    }

    public int countPendingLeaveRequests() {
        return leaveRequestDAO.countPending();
    }
}
