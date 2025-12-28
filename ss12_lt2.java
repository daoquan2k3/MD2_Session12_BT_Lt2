package ss12;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class ss12_lt2 {
    static class Appointment {
        private String appointmentID;//chuỗi gồm 6 ký tự không trùng lặp
        private String patientName;// là một chuỗi có từ 10-50 ký tự
        private String phoneNumber;//là một chuỗi có định dạng số đt di động ở VN
        private LocalDate appointmentDate;// có định dạng dd/mm/yyyy
        private String doctor;//tối đa 200 ký tự

        public Appointment() {
        }

        public Appointment(String appointmentID, String patientName, String phoneNumber, LocalDate appointmentDate, String doctor) {
            this.appointmentID = appointmentID;
            this.patientName = patientName;
            this.phoneNumber = phoneNumber;
            this.appointmentDate = appointmentDate;
            this.doctor = doctor;
        }

        public String getAppointmentID() {
            return this.appointmentID;
        }

        public String getPatientName() {
            return this.patientName;
        }

        public String getPhoneNumber() {
            return this.phoneNumber;
        }

        public LocalDate getAppointmentDate() {
            return this.appointmentDate;
        }

        public String getDoctor() {
            return this.doctor;
        }

        public void setAppointmentID(String appointmentID) {
            this.appointmentID = appointmentID;
        }

        public void setPatientName(String patientName) {
            this.patientName = patientName;
        }

        public void setPhoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
        }

        public void setAppointmentDate(LocalDate appointmentDate) {
            this.appointmentDate = appointmentDate;
        }

        public void setDoctor(String doctor) {
            this.doctor = doctor;
        }

        void inputData(Scanner sc, List<Appointment> list) {
            this.appointmentID = inputID(sc, list);
            this.patientName = inputPatientName(sc);
            this.phoneNumber = inputPhoneNumber(sc);
            this.appointmentDate = inputDate(sc);
            this.doctor = inputDoctor(sc);
        }

        private String inputID(Scanner sc, List<Appointment> list) {
            while (true) {
                System.out.print("Nhập mã lịch hẹn (6 ký tự): ");
                String id = sc.nextLine().trim();
                if (id.length() != 6) {
                    System.err.println("Lỗi: Mã phải đúng 6 ký tự!");
                    continue;
                }
                boolean exists = list.stream().anyMatch(a -> a.getAppointmentID().equals(id));
                if (exists) {
                    System.err.println("Lỗi: Mã lịch hẹn đã tồn tại!");
                } else return id;
            }
        }

        private String inputPatientName(Scanner sc) {
            while (true) {
                System.out.print("Nhập tên bệnh nhân (10-50 ký tự): ");
                String name = sc.nextLine().trim();
                if (name.length() >= 10 && name.length() <= 50) return name;
                System.err.println("Lỗi: Tên phải từ 10-50 ký tự!");
            }
        }

        private String inputPhoneNumber(Scanner sc) {
            while (true) {
                System.out.print("Nhập số điện thoại (VN): ");
                String phone = sc.nextLine().trim();
                // Regex cho số ĐT Việt Nam (ví dụ: 09, 03, 07, 08, 05 + 8 chữ số)
                if (phone.matches("^(03|05|07|08|09)\\d{8}$")) return phone;
                System.err.println("Lỗi: Định dạng số điện thoại không hợp lệ!");
            }
        }

        private LocalDate inputDate(Scanner sc) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            while (true) {
                System.out.print("Nhập ngày hẹn (dd/mm/yyyy): ");
                try {
                    return LocalDate.parse(sc.nextLine(), formatter);
                } catch (DateTimeParseException e) {
                    System.err.println("Lỗi: Sai định dạng ngày (dd/mm/yyyy)!");
                }
            }
        }

        private String inputDoctor(Scanner sc) {
            while (true) {
                System.out.print("Nhập tên bác sĩ (tối đa 200 ký tự): ");
                String doc = sc.nextLine().trim();
                if (!doc.isEmpty() && doc.length() <= 200) return doc;
                System.err.println("Lỗi: Tên bác sĩ không hợp lệ!");
            }
        }

        @Override
        public String toString() {
            return "AppointmentID: " + appointmentID + " patientName: " + patientName + " phoneNumber: " + phoneNumber
                    + " appointmentDate: " + appointmentDate + " doctor: " + doctor;
        }
    }

    static class AppointmentBusiness {
        List<Appointment> list = new ArrayList<>();

        // 1. Thêm lịch hẹn (Dùng vòng lặp kiểm tra trùng mã)
        public void addAppointment(Scanner sc) {
            Appointment a = new Appointment();
            // Gọi hàm inputData đã tách ở bước trước
            a.inputData(sc, list);
            list.add(a);
            System.out.println("Thêm thành công!");
        }

        public void displayAll() {
            if (list.isEmpty()) {
                System.out.println("Danh sách trống.");
                return;
            }
            int n = list.size();
            for (int i = 0; i < n - 1; i++) {
                int minIdx = i;
                for (int j = i + 1; j < n; j++) {
                    if (list.get(j).getAppointmentDate().isBefore(list.get(minIdx).getAppointmentDate())) {
                        minIdx = j;
                    }
                }
                Appointment temp = list.get(minIdx);
                list.set(minIdx, list.get(i));
                list.set(i, temp);
            }

            for (Appointment app : list) {
                System.out.println(app);
            }
        }

        public void searchByPatientName(Scanner sc) {
            System.out.print("Nhập tên bệnh nhân cần tìm: ");
            String name = sc.nextLine().toLowerCase();
            boolean found = false;
            for (Appointment a : list) {
                if (a.getPatientName().toLowerCase().contains(name)) {
                    System.out.println(a);
                    found = true;
                }
            }
            if (!found) System.out.println("Không tìm thấy bệnh nhân nào có tên: " + name);
        }

        public void updateAppointment(Scanner sc) {
            System.out.print("Nhập mã lịch hẹn cần sửa: ");
            String id = sc.nextLine();
            Appointment foundApp = null;

            for (Appointment a : list) {
                if (a.getAppointmentID().equals(id)) {
                    foundApp = a;
                    break;
                }
            }

            if (foundApp != null) {
                System.out.println("Nhập thông tin mới:");
                foundApp.setPatientName(foundApp.inputPatientName(sc));
                foundApp.setPhoneNumber(foundApp.inputPhoneNumber(sc));
                foundApp.setAppointmentDate(foundApp.inputDate(sc));
                foundApp.setDoctor(foundApp.inputDoctor(sc));
                System.out.println("Cập nhật thành công!");
            } else {
                System.out.println("Không tìm thấy mã lịch hẹn: " + id);
            }
        }

        public void deleteAppointment(Scanner sc) {
            System.out.print("Nhập mã cần xóa: ");
            String id = sc.nextLine();
            int index = -1;

            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getAppointmentID().equals(id)) {
                    index = i;
                    break;
                }
            }

            if (index != -1) {
                System.out.print("Bạn có chắc chắn muốn xóa không? (Y/N): ");
                String confirm = sc.nextLine();
                if (confirm.equalsIgnoreCase("Y")) {
                    list.remove(index);
                    System.out.println("Đã xóa thành công.");
                }
            } else {
                System.out.println("Mã lịch hẹn không tồn tại.");
            }
        }

        public void statistics() {
            System.out.println("Tổng số lịch hẹn: " + list.size());
            if (list.isEmpty()) return;

            // Thuật toán đếm số lần xuất hiện của từng bác sĩ dùng vòng lặp
            List<String> doctors = new ArrayList<>();
            List<Integer> counts = new ArrayList<>();

            for (Appointment a : list) {
                String docName = a.getDoctor();
                int index = -1;
                // Kiểm tra bác sĩ này đã có trong danh sách thống kê chưa
                for (int i = 0; i < doctors.size(); i++) {
                    if (doctors.get(i).equals(docName)) {
                        index = i;
                        break;
                    }
                }

                if (index == -1) {
                    doctors.add(docName);
                    counts.add(1);
                } else {
                    counts.set(index, counts.get(index) + 1);
                }
            }

            System.out.println("Thống kê theo bác sĩ:");
            for (int i = 0; i < doctors.size(); i++) {
                System.out.println("- Bác sĩ " + doctors.get(i) + ": " + counts.get(i) + " lịch hẹn");
            }
        }
    }

    static void main() {
        Scanner sc = new Scanner(System.in);
        AppointmentBusiness business = new AppointmentBusiness();
        while (true) {
            System.out.println("******************* QUẢN LÝ LỊCH HẸN *********************");
            System.out.println("1. Thêm lịch hẹn");
            System.out.println("2. Hiện thị danh sách lịch hẹn");
            System.out.println("3. Tìm kiếm lịch hẹn theo tên bệnh nhân");
            System.out.println("4. Cập nhật lịch he theo mã lịch hẹn");
            System.out.println("5. Xóa lịch hẹn theo mã lịch hẹn");
            System.out.println("6. Thống kê");
            System.out.println("7. Thoát");
            System.out.println("**********************************************************");
            System.out.println("Lựa chọn của bạn: ");
            int choice = Integer.parseInt(sc.nextLine());
            switch (choice) {
                case 1:
                    business.addAppointment(sc);
                    break;
                case 2:
                    business.displayAll();
                    break;
                case 3:
                    business.searchByPatientName(sc);
                    break;
                case 4:
                    business.updateAppointment(sc);
                    break;
                case 5:
                    business.deleteAppointment(sc);
                    break;
                case 6:
                    business.statistics();
                    break;
                case 7:
                    System.exit(0);
                default:
                    break;
            }
        }
    }
}
