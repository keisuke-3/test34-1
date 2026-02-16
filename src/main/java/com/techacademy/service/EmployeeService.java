package com.techacademy.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.techacademy.constants.ErrorKinds;
import com.techacademy.entity.Employee;
import com.techacademy.repository.EmployeeRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeService(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

 // 従業員更新
    @Transactional
    public ErrorKinds update(Employee employee, String code) {

        // codeを使用してfindByCodeメソッドから更新前のEmploee(例：beforeEmployee等の別名称で定義)を取得
     // 更新前データ取得
        Employee beforeEmployee = employeeRepository
                .findById(code)
                .orElse(null);

        if (beforeEmployee == null) {
            return ErrorKinds.BLANK_ERROR;
        }
        // パスワードチェック処理
        // employeeのgetPassword()がemptyだった場合
            // employee.setPasswordメソッドへbeforeEmployee.getPassword()をセット
        if (employee.getPassword() == null || employee.getPassword().isEmpty()) {

            // 変更しない（元の値を保持）
            employee.setPassword(beforeEmployee.getPassword());

        } else {
        // employeeのgetPassword()がempty以外だった場合
        if (employee.getPassword() == null || employee.getPassword().isEmpty()) {

            // 変更しない（元の値を保持）
            employee.setPassword(beforeEmployee.getPassword());

        } else {
            // employeePasswordCheckメソッドへemployeeを指定して実施。ErrorKindsクラスでで結果を取得
        ErrorKinds result = employeePasswordCheck(employee);
            // 結果がErrorKinds.CHECK_OK以外だった場合はresultの値をreturn
        if (result != ErrorKinds.CHECK_OK) {
            return result;
           }
        }
        }
        // employee.setDeleteFlgメソッドへbeforeEmployee.isDeleteFlg()をセット
        // employee.setCreatedAtメソッドへbeforeEmployee.getCreatedAt()をセット
        employee.setDeleteFlg(beforeEmployee.isDeleteFlg());
        employee.setCreatedAt(beforeEmployee.getCreatedAt());

        // employee.setUpdatedAtメソッドへLocalDateTime.now()をセット
        employee.setUpdatedAt(LocalDateTime.now());
        // employeeRepository.saveメソッドを引数employeeで実施
        employeeRepository.save(employee);
        // ErrorKinds.SUCCESSをretrun
        return ErrorKinds.SUCCESS;
     }

    // 従業員保存
    @Transactional
    public ErrorKinds save(Employee employee) {

        // パスワードチェック
        ErrorKinds result = employeePasswordCheck(employee);
        if (ErrorKinds.CHECK_OK != result) {
            return result;
        }

        // 従業員番号重複チェック
        if (findByCode(employee.getCode()) != null) {
            return ErrorKinds.DUPLICATE_ERROR;
        }

        employee.setDeleteFlg(false);

        LocalDateTime now = LocalDateTime.now();
        employee.setCreatedAt(now);
        employee.setUpdatedAt(now);

        employeeRepository.save(employee);
        return ErrorKinds.SUCCESS;
    }

    // 従業員削除
    @Transactional
    public ErrorKinds delete(String code, UserDetail userDetail) {

        // 自分を削除しようとした場合はエラーメッセージを表示
        if (code.equals(userDetail.getEmployee().getCode())) {
            return ErrorKinds.LOGINCHECK_ERROR;
        }
        Employee employee = findByCode(code);
        LocalDateTime now = LocalDateTime.now();
        employee.setUpdatedAt(now);
        employee.setDeleteFlg(true);

        return ErrorKinds.SUCCESS;
    }

    // 従業員一覧表示処理
    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }

    // 1件を検索
    public Employee findByCode(String code) {
        // findByIdで検索
        Optional<Employee> option = employeeRepository.findById(code);
        // 取得できなかった場合はnullを返す
        Employee employee = option.orElse(null);
        return employee;
    }

    /** Userを1件検索して返す */
    public Employee getEmployee(String code) {
        return employeeRepository.findById(code).get();
    }

    // 従業員パスワードチェック
    private ErrorKinds employeePasswordCheck(Employee employee) {

        // 従業員パスワードの半角英数字チェック処理
        if (isHalfSizeCheckError(employee)) {

            return ErrorKinds.HALFSIZE_ERROR;
        }

        // 従業員パスワードの8文字～16文字チェック処理
        if (isOutOfRangePassword(employee)) {

            return ErrorKinds.RANGECHECK_ERROR;
        }

        employee.setPassword(passwordEncoder.encode(employee.getPassword()));

        return ErrorKinds.CHECK_OK;
    }

    // 従業員パスワードの半角英数字チェック処理
    private boolean isHalfSizeCheckError(Employee employee) {

        // 半角英数字チェック
        Pattern pattern = Pattern.compile("^[A-Za-z0-9]+$");
        Matcher matcher = pattern.matcher(employee.getPassword());
        return !matcher.matches();
    }

    // 従業員パスワードの8文字～16文字チェック処理
    public boolean isOutOfRangePassword(Employee employee) {

        // 桁数チェック
        int passwordLength = employee.getPassword().length();
        return passwordLength < 8 || 16 < passwordLength;
    }

}
