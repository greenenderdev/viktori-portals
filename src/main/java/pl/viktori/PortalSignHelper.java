package pl.viktori;

import net.minecraft.block.entity.SignText;
import net.minecraft.text.Text;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PortalSignHelper {

    public static final PortalSignHelper INSTANCE = new PortalSignHelper();
    private static final Pattern PORTAL_ENTRANCE_PATTERN = Pattern.compile("=#(\\S+?)#=");;
    private static final Pattern PORTAL_EXIT_PATTERN = Pattern.compile("@(\\S+)");;

    private PortalSignHelper() {}


    private Optional<String> getValueFromSignUsingPattern(List<String> textLines, Pattern pattern) {
        for (String rawString: textLines) {
            Matcher matcher = pattern.matcher(rawString);
            if (matcher.find()) {
                String mask = matcher.group(1); // bez #
                return Optional.of(mask);
            }
        }
        return Optional.empty();
    }

    public Optional<String> getExitValueFromSignText(List<String> textLines) {
        return getValueFromSignUsingPattern(textLines, PORTAL_EXIT_PATTERN);
    }

    public Optional<String> getEntranceValueFromSignText(SignText signText) {
        return getValueFromSignUsingPattern(signTextToStringList(signText), PORTAL_ENTRANCE_PATTERN);
    }

    public static List<String> signTextToStringList(SignText signText) {
        return Arrays.stream(signText.getMessages(false)).map(Text::getString).toList();
    }

}
