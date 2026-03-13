package com.online.pdai.controller;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import com.online.pdai.dto.request.ForgotPasswordRequest;
import com.online.pdai.dto.request.LoginRequest;
import com.online.pdai.dto.request.RefreshTokenRequest;
import com.online.pdai.dto.request.ResetPasswordRequest;
import com.online.pdai.dto.request.UserRequest;
import com.online.pdai.dto.request.UserSearchRequest;
import com.online.pdai.dto.request.UserStatisticRequest;
import com.online.pdai.dto.response.Response;
import com.online.pdai.dto.response.TokenDTO;
import com.online.pdai.dto.response.UserDTO;
import com.online.pdai.dto.response.UserStatisticDTO;
import com.online.pdai.service.AuthService;
import com.online.pdai.service.UserService;
import com.online.pdai.service.UserStatisticService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "API quản lý người dùng và xác thực")
public class UserController {
    private final AuthService authService;
    private final UserService userService;
    private final UserStatisticService userStatisticService;

    @PostMapping("/register")
    @Operation(
            summary = "Đăng ký tài khoản mới",
            description = "Tạo tài khoản người dùng mới trong hệ thống",
            security = @SecurityRequirement(name = "none"))
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Đăng ký thành công",
                        content = @Content(schema = @Schema(implementation = UserDTO.class))),
                @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
                @ApiResponse(responseCode = "1011", description = "Người dùng đã tồn tại (USER_IS_ALREADY_EXIST)"),
                @ApiResponse(responseCode = "1018", description = "Không thể gửi email chào mừng (CANT_NOT_SEND_EMAIL)")
            })
    public Response<UserDTO> register(@RequestBody UserRequest request) {
        UserDTO user = userService.register(request);
        return Response.of(user);
    }

    @PostMapping("/login")
    @Operation(
            summary = "Đăng nhập",
            description = "Đăng nhập vào hệ thống và nhận JWT token",
            security = @SecurityRequirement(name = "none"))
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Đăng nhập thành công",
                        content = @Content(schema = @Schema(implementation = TokenDTO.class))),
                @ApiResponse(responseCode = "401", description = "Thông tin đăng nhập không hợp lệ"),
                @ApiResponse(responseCode = "1001", description = "Xác thực thất bại (UNAUTHENTICATED)"),
                @ApiResponse(responseCode = "1002", description = "Người dùng không tồn tại (USER_NOT_EXISTED)"),
                @ApiResponse(responseCode = "1005", description = "Không thể tạo token (CAN_NOT_CREATE_TOKEN)")
            })
    public Response<TokenDTO> login(@RequestBody LoginRequest request) {
        TokenDTO token = authService.loginPDAI(request);
        return Response.of(token);
    }

    @PostMapping("/refresh-token")
    @Operation(
            summary = "Làm mới token",
            description = "Làm mới JWT token bằng refresh token",
            security = @SecurityRequirement(name = "none"))
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Làm mới token thành công",
                        content = @Content(schema = @Schema(implementation = TokenDTO.class))),
                @ApiResponse(responseCode = "401", description = "Refresh token không hợp lệ"),
                @ApiResponse(responseCode = "1006", description = "Token không hợp lệ (TOKEN_INVALID)"),
                @ApiResponse(
                        responseCode = "1007",
                        description = "Chữ ký token không hợp lệ (TOKEN_SIGNATURE_INVALID)"),
                @ApiResponse(responseCode = "1008", description = "Token hết hạn (TOKEN_EXPIRED)")
            })
    public Response<TokenDTO> refreshToken(@RequestBody RefreshTokenRequest request) {
        TokenDTO token = authService.refreshToken(request);
        return Response.of(token);
    }

    @PutMapping("/lock/{userId}")
    @Operation(summary = "Khóa tài khoản", description = "Khóa tài khoản người dùng theo ID")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Khóa thành công"),
                @ApiResponse(responseCode = "404", description = "Không tìm thấy người dùng"),
                @ApiResponse(responseCode = "1001", description = "Chưa xác thực (UNAUTHENTICATED)"),
                @ApiResponse(responseCode = "1002", description = "Người dùng không tồn tại (USER_NOT_EXISTED)")
            })
    public Response<Void> lock(
            @Parameter(description = "ID của người dùng", required = true) @PathVariable UUID userId) {
        userService.lock(userId);
        return Response.ok();
    }

    @PutMapping("/unlock/{userId}")
    @Operation(summary = "Mở khóa tài khoản", description = "Mở khóa tài khoản người dùng theo ID")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Mở khóa thành công"),
                @ApiResponse(responseCode = "404", description = "Không tìm thấy người dùng"),
                @ApiResponse(responseCode = "1001", description = "Chưa xác thực (UNAUTHENTICATED)"),
                @ApiResponse(responseCode = "1002", description = "Người dùng không tồn tại (USER_NOT_EXISTED)")
            })
    public Response<Void> unlock(
            @Parameter(description = "ID của người dùng", required = true) @PathVariable UUID userId) {
        userService.unlock(userId);
        return Response.ok();
    }

    @GetMapping("/search")
    @Operation(summary = "Tìm kiếm người dùng", description = "Tìm kiếm người dùng theo các tiêu chí")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Tìm kiếm thành công",
                        content = @Content(schema = @Schema(implementation = UserDTO.class))),
                @ApiResponse(responseCode = "1001", description = "Chưa xác thực (UNAUTHENTICATED)")
            })
    public Response<List<UserDTO>> search(UserSearchRequest request) {
        List<UserDTO> users = userService.search(request);
        return Response.of(users);
    }

    @PostMapping("/forgot-password")
    @Operation(
            summary = "Quên mật khẩu",
            description = "Gửi mã OTP qua email để đặt lại mật khẩu",
            security = @SecurityRequirement(name = "none"))
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "OTP đã được gửi qua email"),
                @ApiResponse(responseCode = "404", description = "Email không tồn tại trong hệ thống"),
                @ApiResponse(responseCode = "1002", description = "Người dùng không tồn tại (USER_NOT_EXISTED)"),
                @ApiResponse(responseCode = "1018", description = "Không thể gửi email (CANT_NOT_SEND_EMAIL)")
            })
    public Response<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        userService.forgotPassword(request);
        return Response.ok();
    }

    @PostMapping("/reset-password")
    @Operation(
            summary = "Đặt lại mật khẩu",
            description = "Đặt lại mật khẩu mới bằng OTP",
            security = @SecurityRequirement(name = "none"))
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Đặt lại mật khẩu thành công"),
                @ApiResponse(responseCode = "400", description = "OTP không hợp lệ hoặc đã hết hạn"),
                @ApiResponse(responseCode = "1002", description = "Người dùng không tồn tại (USER_NOT_EXISTED)"),
                @ApiResponse(responseCode = "1019", description = "Mã OTP không hợp lệ (INVALID_OTP)"),
                @ApiResponse(responseCode = "1020", description = "Mã OTP đã hết hạn (OTP_EXPIRED)"),
                @ApiResponse(responseCode = "1018", description = "Không thể gửi email xác nhận (CANT_NOT_SEND_EMAIL)")
            })
    public Response<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        userService.resetPassword(request);
        return Response.ok();
    }

    @PostMapping("/statistics/registration")
    @Operation(summary = "Thống kê user đăng ký", description = "Thống kê số user đăng ký theo ngày/tháng/năm")
    public Response<List<UserStatisticDTO>> registrationStatistic(@Valid @RequestBody UserStatisticRequest request) {
        return Response.of(userStatisticService.aggregate(request));
    }
}
