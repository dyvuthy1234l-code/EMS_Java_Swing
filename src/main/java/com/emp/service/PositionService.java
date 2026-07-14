package com.emp.service;

import com.emp.dao.PositionDAO;
import com.emp.model.Position;

import java.util.List;

public class PositionService {
    private PositionDAO positionDAO = new PositionDAO();

    public List<Position> getAllPositions() {
        return positionDAO.findAll();
    }

    public Position getPositionById(int id) {
        return positionDAO.findById(id);
    }

    public boolean savePosition(Position position) {
        if (positionDAO.existsByName(position.getPositionName())) {
            return false;
        }
        return positionDAO.save(position);
    }

    public boolean updatePosition(Position position) {
        return positionDAO.update(position);
    }

    public boolean deletePosition(int id) {
        return positionDAO.delete(id);
    }
}
