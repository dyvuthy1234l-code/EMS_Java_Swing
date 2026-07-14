# UI Theme Redesign Notes

Use this theme as the baseline for future Employee Management System Java Swing forms.

- `UITheme.BACKGROUND`: `new Color(235, 243, 254)` for the soft sky-blue page background.
- `UITheme.PANEL`: `Color.WHITE` so table and form containers stand out cleanly.
- Admin and employee sidebars use `setPreferredSize(new Dimension(250, 0))`.
- Sidebar menu buttons should set `button.setAlignmentX(Component.CENTER_ALIGNMENT)` and `button.setHorizontalAlignment(SwingConstants.CENTER)` inside `createMenuButton()`, with white bold text, square light borders, and a blue active background.
- Dashboard summary cards use soft pastel backgrounds:
  - Employees: `new Color(225, 239, 254)`, value text `new Color(24, 76, 120)`.
  - Departments: `new Color(230, 245, 233)`, value text `new Color(27, 94, 32)`.
  - Attendance Today: `new Color(254, 243, 199)`, value text `new Color(143, 89, 2)`.
  - Pending Leave or Salary Records: `new Color(243, 232, 255)`, value text `new Color(74, 20, 140)`.
- `LoginForm` brand panel uses `/img/bg.jpg` through a custom `BackgroundPanel` with image opacity `0.7f`, blended with `UITheme.PRIMARY`.
