package services;

import dao.RoomsDAO;
import dao.DevicesDAO;
import models.Rooms;
import models.Devices;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

public class AssetService {
    private RoomsDAO roomsDAO;
    private DevicesDAO devicesDAO;

    public AssetService() {
        this.roomsDAO = new RoomsDAO();
        this.devicesDAO = new DevicesDAO();
    }

    public List<Rooms> getAllRooms() {
        return roomsDAO.selectAll();
    }

    public List<Devices> getAllDevices() {
        return devicesDAO.selectAll();
    }

    public List<Devices> getDevicesByRoom(int roomId) {
        return devicesDAO.selectAll().stream()
                .filter(d -> d.getLocation() == roomId)
                .collect(Collectors.toList());
    }

    public List<Devices> getMyDevices(String ownerName) {
        return devicesDAO.selectAll().stream()
                .filter(d -> d.getOwner().equalsIgnoreCase(ownerName))
                .collect(Collectors.toList());
    }

    public boolean reportBrokenDevice(int deviceId, int brokenTagId) {
        Devices device = devicesDAO.selectById(deviceId);
        if (device != null) {
            device.setTagId(brokenTagId);
            return devicesDAO.update(device);
        }
        return false;
    }

    public List<Rooms> getRoomsManagedByMe(int userId) {
        return roomsDAO.selectAll().stream()
                .filter(r -> r.getManager() == userId)
                .collect(Collectors.toList());
    }

    public boolean addRoom(Rooms room) {
        return roomsDAO.insert(room);
    }

    public boolean updateRoom(Rooms room) {
        return roomsDAO.update(room);
    }

    public boolean deleteRoom(int roomId) {
        List<Devices> devicesInRoom = getDevicesByRoom(roomId);
        if (devicesInRoom != null && !devicesInRoom.isEmpty()) {
            return false;
        }
        return roomsDAO.delete(roomId);
    }

    public boolean addDevice(Devices device) {
        return devicesDAO.insert(device);
    }

    public boolean updateDevice(Devices device) {
        return devicesDAO.update(device);
    }

    public boolean deleteDevice(int deviceId) {
        return devicesDAO.delete(deviceId);
    }

    public Map<String, Integer> getDeviceStatusStats() {
        Map<String, Integer> stats = new HashMap<>();
        List<Devices> all = devicesDAO.selectAll();

        int tot = (int) all.stream().filter(d -> d.getTagId() != 19 && d.getTagId() != 20).count();
        int sua = (int) all.stream().filter(d -> d.getTagId() == 20).count();
        int hng = (int) all.stream().filter(d -> d.getTagId() == 19).count();

        stats.put("Hoạt động tốt", tot);
        stats.put("Cần sửa chữa", sua);
        stats.put("Hỏng", hng);
        return stats;
    }

    public Map<String, Integer> getDeviceDistributionByRoom() {
        Map<String, Integer> stats = new HashMap<>();
        List<Rooms> allRooms = roomsDAO.selectAll();
        List<Devices> allDevices = devicesDAO.selectAll();

        for (Rooms room : allRooms) {
            int count = (int) allDevices.stream()
                    .filter(d -> d.getLocation() == room.getRoomId())
                    .count();
            stats.put(room.getRoomName(), count);
        }
        return stats;
    }

    public List<Devices> getUrgentRepairList() {
        return devicesDAO.selectAll().stream()
                .filter(d -> d.getTagId() == 19 || d.getTagId() == 20)
                .collect(Collectors.toList());
    }
}