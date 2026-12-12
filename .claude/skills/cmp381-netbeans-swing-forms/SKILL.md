---
name: cmp381-netbeans-swing-forms
description: Use when creating or editing Swing forms for CMP381 labs as NetBeans GUI Builder files (.form + .java) — JFrame main window with menu, JInternalFrame exercise windows, GroupLayout layout rules, color and menu XML, and fixing "Form Loaded With Errors" warnings. Trigger on any .form edit, "form trong Design", menu không hiện, form không mở được trong NetBeans.
---

# Form NetBeans cho CMP381

Mỗi form là một cặp file: `FrmXxx.form` (NetBeans đọc để hiển thị tab Design) và `FrmXxx.java` (mã nguồn; khối `initComponents()` nằm trong `//GEN-BEGIN:initComponents`). Mục tiêu: mở được trong Design không cảnh báo, chạy đúng, và trông giống hình trong sách.

## 1. Nguyên tắc

- **NetBeans là nguồn sự thật sau khi đã lưu.** Khi người dùng mở và lưu form trong Design, NetBeans ghi lại `.form` và sinh lại `initComponents()`. Từ thời điểm đó, không sinh lại file bằng script (sẽ mất chỉnh sửa trong Design).
- Logic không do NetBeans sinh (listener, `setJMenuBar`, cấu hình thêm) đặt trong **constructor**, ngay sau `initComponents()`.
- Hiển thị tiếng Việt có dấu; identifier ASCII.

## 2. Form chính (JFrame + menu + JDesktopPane)

Cấu trúc `.form`:
- `<Form ... type="org.netbeans.modules.form.forminfo.JFrameFormInfo">`
- `<NonVisualComponents>` chứa `<Container class="javax.swing.JMenuBar" name="menuBar">`; menu là `<Menu class="javax.swing.JMenu">`, mục là `<MenuItem class="javax.swing.JMenuItem">`.
- Component `<Component class="javax.swing.JDesktopPane" name="desktop"/>` chiếm toàn bộ vùng (layout một hàng, `max="32767"`).

Constructor bắt buộc:

```java
public ThucHanhN() {
    initComponents();
    setJMenuBar(menuBar);   // NetBeans khong sinh dong nay khi luu lai form
    mnuX.addActionListener(e -> moCua(new FrmX()));
}
```

Lỗi đã gặp: sau khi NetBeans lưu form, menu biến mất (cửa sổ chỉ có vùng xanh). Nguyên nhân: `setJMenuBar` không còn trong `initComponents`. Sửa: đặt trong constructor như trên.

Mở cửa sổ con:

```java
private void moCua(JInternalFrame f) {
    int n = desktop.getAllFrames().length;
    f.setLocation(20 + 25 * n, 20 + 25 * n);
    desktop.add(f);
    f.setVisible(true);
}
```

## 3. Cửa sổ bài tập (JInternalFrame)

- `JInternalFrameFormInfo`, thuộc tính `closable=true`, `defaultCloseOperation=2` (DISPOSE_ON_CLOSE).
- Nút "Thoát" gọi `dispose()`.
- Kết thúc `initComponents()` bằng `pack()`.

## 4. Bố cục GroupLayout — quy tắc để thẳng hàng

Mẫu đã dùng và cho kết quả tốt:
- Hàng bắt đầu bằng nhãn → nhãn vào **cột A chung**, phần còn lại của hàng vào **cột B chung**. Nhờ đó các nhãn và ô nhập thẳng cột.
- Hàng chỉ có nút bấm → đặt vào cột B để nút thẳng với ô nhập.
- Danh sách/khung lớn (`JScrollPane`, `JDesktopPane`) → một hàng riêng, căng cả chiều ngang.
- Ô nhập có độ rộng cố định (ô octet, ô số) → `max` không tăng; ô kết quả và ô nhập văn bản → tăng theo chiều ngang.
- Hàng dọc: căn đường cơ sở (`BASELINE`) cho các thành phần cùng hàng.

Thuộc tính trong `.form` thường gặp:
- `columns` (int), `text` (String), `editable` (boolean false cho ô kết quả).
- Màu nền:

```xml
<Property name="background" type="java.awt.Color" editor="org.netbeans.beaninfo.editors.ColorEditor">
  <Color blue="cc" green="ff" red="cc" type="rgb"/>
</Property>
```

Viết `red="..."`/`rgb="..."` trực tiếp trên `<Property>` sẽ gây cảnh báo "property value is missing".

## 5. Cảnh báo "Form Loaded With Errors"

- Đọc dòng `Error in loading component property: [...]->name->property`. Đó là thuộc tính sai định dạng; sửa đúng dạng trong bảng trên.
- Kiểm tra XML hợp lệ trước khi mở NetBeans:

```bash
python3 -c "import xml.dom.minidom as m,sys; m.parse(sys.argv[1]); print('XML OK')" src/thuchanhN/FrmX.form
```

- Với menu, NetBeans dùng `<Menu>`/`<MenuItem>`. Tên thẻ `<Container class="javax.swing.JMenu">` không được NetBeans đọc đúng.

## 6. Kiểm tra sau khi sửa

1. `javac -encoding UTF-8 -d build/classes src/thuchanhN/*.java` — không lỗi.
2. Khởi tạo mọi form headless trong `TestSuite` (`new FrmX()`) — bắt lỗi `.java` lệch với `.form`.
3. Render ra PNG (skill `cmp381-test-and-verify`) và xem bố cục.
4. Mở trong NetBeans: tab Design không cảnh báo, F6 build được.

## 7. Không làm

- Không sinh lại `.form`/`.java` bằng script sau khi đã lưu trong NetBeans.
- Không đặt `setJMenuBar`, listener trong vùng `GEN-BEGIN:initComponents`.
- Không để `javac.source=27` trong `project.properties`.
