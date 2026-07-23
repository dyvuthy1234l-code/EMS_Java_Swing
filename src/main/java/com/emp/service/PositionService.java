package com.emp.service;

import com.emp.dao.PositionDAO;
import com.emp.model.Position;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import com.emp.util.SecurityUtil;

public class PositionService {
    private static final CopyOnWriteArrayList<Runnable> CHANGE_LISTENERS = new CopyOnWriteArrayList<>();
    private PositionDAO positionDAO = new PositionDAO();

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

    public List<Position> getAllPositions() {
        return positionDAO.findAll();
    }

    public Position getPositionById(int id) {
        return positionDAO.findById(id);
    }

    public boolean savePosition(Position position) {
        SecurityUtil.requireAdmin();
        if (positionDAO.existsByName(position.getPositionName())) {
            return false;
        }
        boolean success = positionDAO.save(position);
        if (success) {
            notifyChanged();
        }
        return success;
    }

    public boolean updatePosition(Position position) {
        SecurityUtil.requireAdmin();
        if (positionDAO.existsByNameAndNotId(position.getPositionName(), position.getId())) {
            return false;
        }
        boolean success = positionDAO.update(position);
        if (success) {
            notifyChanged();
        }
        return success;
    }

    public boolean deletePosition(int id) {
        SecurityUtil.requireAdmin();
        com.emp.dao.EmployeeDAO employeeDAO = new com.emp.dao.EmployeeDAO();
        if (employeeDAO.existsByPositionId(id)) {
            return false;
        }
        boolean success = positionDAO.delete(id);
        if (success) {
            notifyChanged();
        }
        return success;
    }
}
