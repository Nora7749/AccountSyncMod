package com.example.accountsync.screen;

import com.example.accountsync.network.LoginPacket;
import com.example.accountsync.network.ModNetwork;
import com.example.accountsync.network.RegisterPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.network.PacketDistributor;

public class LoginScreen extends Screen {

    private EditBox usernameField;
    private EditBox passwordField;
    private String status = "";

    public LoginScreen() {
        super(Component.translatable("screen.accountsync.login"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        usernameField = new EditBox(this.font, cx - 80, cy - 40, 160, 20,
                Component.literal("用户名"));
        usernameField.setMaxLength(16);
        usernameField.setHint(Component.literal("用户名"));
        addWidget(usernameField);

        passwordField = new EditBox(this.font, cx - 80, cy - 10, 160, 20,
                Component.literal("密码"));
        passwordField.setMaxLength(32);
        passwordField.setHint(Component.literal("密码"));
        passwordField.setMaskChar('*');
        addWidget(passwordField);

        addRenderableWidget(Button.builder(Component.literal("登录"),
                        b -> submit(false))
                .pos(cx - 82, cy + 22).size(78, 20).build());
        addRenderableWidget(Button.builder(Component.literal("注册"),
                        b -> submit(true))
                .pos(cx + 4, cy + 22).size(78, 20).build());

        setInitialFocus(usernameField);
    }

    private void submit(boolean register) {
        String user = usernameField.getValue().trim();
        String pass = passwordField.getValue();
        if (user.isEmpty() || pass.isEmpty()) {
            status = "§c用户名和密码不能为空";
            return;
        }
        if (register) {
            ModNetwork.CHANNEL.send(PacketDistributor.SERVER.noArg(),
                    new RegisterPacket(user, pass));
            status = "§e正在注册...";
        } else {
            ModNetwork.CHANNEL.send(PacketDistributor.SERVER.noArg(),
                    new LoginPacket(user, pass));
            status = "§e正在登录...";
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        int cx = this.width / 2;
        int cy = this.height / 2;
        g.drawCenteredString(this.font, "账号登录系统", cx, cy - 60, 0xFFFFFF);
        if (!status.isEmpty()) {
            g.drawCenteredString(this.font, status, cx, cy + 50, 0xFFFFFF);
        }
        super.render(g, mouseX, mouseY, partial);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false; // 禁止 ESC 关闭，必须登录
    }
}
