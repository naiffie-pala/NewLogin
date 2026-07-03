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

public final class RegisterDialog {

    private static final String KEY_PASSWORD = "password";
    private static final String KEY_CONFIRM = "confirm";
    private static final int MIN_LENGTH = 4;

    private final NewLogin plugin;

    public RegisterDialog(NewLogin plugin) {
        this.plugin = plugin;
    }

    public Dialog build(boolean forced) {
        LangManager lang = plugin.getLangManager();

        ActionButton secondaryButton = forced
                ? ActionButton.builder(lang.get("register.quit-button"))
                  .tooltip(lang.get("register.quit-tooltip"))
                  .action(DialogAction.customClick(
                          this::handleQuit,
                          ClickCallback.Options.builder().uses(1).build()))
                  .build()
                : ActionButton.builder(lang.get("register.cancel-button"))
                  .action(null)
                  .build();

        return Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(lang.get("register.title"))
                        .canCloseWithEscape(!forced)
                        .body(List.of(
                                DialogBody.plainMessage(lang.get(
                                        forced ? "register.body-forced" : "register.body"))
                        ))
                        .inputs(List.of(
                                DialogInput.text(KEY_PASSWORD, lang.get("register.password-label"))
                                        .width(250)
                                        .maxLength(64)
                                        .build(),
                                DialogInput.text(KEY_CONFIRM, lang.get("register.confirm-label"))
                                        .width(250)
                                        .maxLength(64)
                                        .build()
                        ))
                        .build()
                )
                .type(DialogType.confirmation(
                        ActionButton.builder(lang.get("register.validate-button"))
                                .tooltip(lang.get("register.validate-tooltip"))
                                .action(DialogAction.customClick(
                                        (view, audience) -> handleSubmit(view, audience, forced),
                                        ClickCallback.Options.builder().uses(1).build()))
                                .build(),
                        secondaryButton
                ))
        );
    }

    private void handleSubmit(DialogResponseView view, Audience audience, boolean forced) {
        if (!(audience instanceof Player player)) {
            return;
        }

        LangManager lang = plugin.getLangManager();
        String password = view.getText(KEY_PASSWORD);
        String confirm = view.getText(KEY_CONFIRM);

        if (password == null || confirm == null || password.isEmpty()) {
            player.sendMessage(lang.get("register.error.invalid-password"));
            player.showDialog(build(forced));
            return;
        }

        if (password.length() < MIN_LENGTH) {
            player.sendMessage(lang.get("register.error.too-short", MIN_LENGTH));
            player.showDialog(build(forced));
            return;
        }

        if (!password.equals(confirm)) {
            player.sendMessage(lang.get("register.error.mismatch"));
            player.showDialog(build(forced));
            return;
        }

        String hash = PasswordUtil.hash(password);
        plugin.getPlayerDataStore().registerHash(player.getUniqueId(), hash);
        plugin.getAuthManager().setAuthenticated(player.getUniqueId());

        player.sendMessage(lang.get("register.success"));
        audience.closeDialog();
    }

    private void handleQuit(DialogResponseView view, Audience audience) {
        if (audience instanceof Player player) {
            player.kick(plugin.getLangManager().get("register.kick-quit"));
        }
    }
}