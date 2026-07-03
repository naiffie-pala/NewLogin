package me.naiffie.newlogin;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.event.ClickCallback;
import org.bukkit.entity.Player;

import java.util.List;

public final class LoginDialog {

    private static final String KEY_PASSWORD = "password";

    private final NewLogin plugin;

    public LoginDialog(NewLogin plugin) {
        this.plugin = plugin;
    }

    public Dialog build() {
        LangManager lang = plugin.getLangManager();

        return Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(lang.get("login.title"))
                        .canCloseWithEscape(false)
                        .body(List.of(
                                DialogBody.plainMessage(lang.get("login.body"))
                        ))
                        .inputs(List.of(
                                DialogInput.text(KEY_PASSWORD, lang.get("login.password-label"))
                                        .width(250)
                                        .maxLength(64)
                                        .build()
                        ))
                        .build()
                )
                .type(DialogType.confirmation(
                        ActionButton.builder(lang.get("login.validate-button"))
                                .tooltip(lang.get("login.validate-tooltip"))
                                .action(DialogAction.customClick(
                                        this::handleSubmit,
                                        ClickCallback.Options.builder().uses(1).build()))
                                .build(),
                        ActionButton.builder(lang.get("login.quit-button"))
                                .tooltip(lang.get("login.quit-tooltip"))
                                .action(DialogAction.customClick(
                                        this::handleQuit,
                                        ClickCallback.Options.builder().uses(1).build()))
                                .build()
                ))
        );
    }

    private void handleSubmit(DialogResponseView view, Audience audience) {
        if (!(audience instanceof Player player)) {
            return;
        }

        LangManager lang = plugin.getLangManager();
        String password = view.getText(KEY_PASSWORD);
        String hash = plugin.getPlayerDataStore().getHash(player.getUniqueId());

        if (password == null || password.isEmpty() || hash == null
                || !PasswordUtil.matches(password, hash)) {
            player.sendMessage(lang.get("login.error.wrong-password"));
            player.showDialog(build());
            return;
        }

        plugin.getAuthManager().setAuthenticated(player.getUniqueId());
        player.sendMessage(lang.get("login.success"));
        audience.closeDialog();
    }

    private void handleQuit(DialogResponseView view, Audience audience) {
        if (audience instanceof Player player) {
            player.kick(plugin.getLangManager().get("login.kick-quit"));
        }
    }
}