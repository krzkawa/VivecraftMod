package org.vivecraft.client_vr.provider.openxr.control;

import net.minecraft.client.KeyMapping;
import org.joml.Vector2f;
import org.joml.Vector2fc;
import org.vivecraft.client_vr.provider.control.ActionType;
import org.vivecraft.client_vr.provider.control.ControllerType;
import org.vivecraft.client_vr.provider.control.InputAction;
import org.vivecraft.client_vr.provider.control.VRInputActionSet;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class XRInputAction extends InputAction {

    private final Map<String, List<HandedAction>> handles = new HashMap<>();
    public int activeAction;

    /**
     * @param handle handle of the OpenXR action
     * @param hand   controller the input is on
     * @param action how the input is read
     * @param origin path of the input, two actions with the same origin are on the same button
     */
    public record HandedAction(Long handle, ControllerType hand, ActionType action, long origin) {}

    public final List<DigitalData> digitalData = new ArrayList<>();
    public final List<AnalogData> analogData = new ArrayList<>();

    public XRInputAction(
        KeyMapping keyMapping, String requirement, ActionType type, VRInputActionSet actionSetOverride)
    {
        super(keyMapping, requirement, type, actionSetOverride);
        this.type = null; //No global type, type is part of the

        for (int c = 0; c < ControllerType.values().length; c++) {
            this.enabled[c] = true;
        }
    }

    public List<HandedAction> getHandle(String controller) {
        return handles.getOrDefault(controller, List.of());
    }

    public void addHandle(String controller, Long handle, ControllerType hand, ActionType actionType, long origin) {
        this.handles.computeIfAbsent(controller, c -> new ArrayList<>())
            .add(new HandedAction(handle, hand, actionType, origin));
        this.analogData.add(new AnalogData());
        this.digitalData.add(new DigitalData());
    }

    private List<DigitalData> digitalData() {
        return this.digitalData;
    }

    private List<AnalogData> analogData() {
        return this.analogData;
    }

    /**
     * @return if the data of the given index belongs to this action, handed actions only use the data of the current hand
     */
    private boolean isForCurrentHand(int index) {
        return !this.isHanded() || this.digitalData.get(index).hand == this.currentHand;
    }

    /**
     * releases all inputs that weren't read, because their controller is off or asleep
     *
     * @param read indices that were read
     */
    public void releaseUnread(BitSet read) {
        for (int i = 0; i < this.digitalData.size(); i++) {
            if (read.get(i)) continue;
            DigitalData digital = this.digitalData.get(i);
            digital.isChanged = digital.state;
            digital.state = false;
            digital.isActive = false;
            digital.hold = false;
            AnalogData analog = this.analogData.get(i);
            analog.x = analog.y = analog.deltaX = analog.deltaY = 0.0F;
            analog.isChanged = false;
            analog.isActive = false;
        }
    }

    @Override
    public boolean isActive() {
        for (int i = 0; i < this.digitalData().size(); i++) {
            // the data is active for every type
            if (this.isForCurrentHand(i) && this.digitalData().get(i).isActive) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isButtonPressed() {
        for (int i = 0; i < this.digitalData().size(); i++) {
            DigitalData data = this.digitalData().get(i);
            if (data.type == null || !this.isForCurrentHand(i)) {
                continue;
            }
            switch (data.type) {
                case DOUBLE_PRESS -> {
                    if (data.doublePress) {
                        this.activeAction = i;
                        return true;
                    }
                }
                case LONG_PRESS -> {
                    if (data.longPress) {
                        this.activeAction = i;
                        return true;
                    }
                }
                case HOLD -> {
                    if (data.hold) {
                        this.activeAction = i;
                        return true;
                    }
                }
                case TOGGLE -> {
                    if (data.toggle) {
                        this.activeAction = i;
                        return true;
                    }
                }
            }
            if (data.state) {
                this.activeAction = i;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isButtonChanged() {
        for (int i = 0; i < this.digitalData().size(); i++) {
            if (this.isForCurrentHand(i) && this.digitalData().get(i).isChanged) {
                this.activeAction = i;
                return true;
            }
        }
        return false;
    }

    @Override
    public long getLastOrigin() {
        if (this.activeAction < this.digitalData().size() && this.isForCurrentHand(this.activeAction)) {
            return this.digitalData().get(this.activeAction).activeOrigin;
        }
        // nothing was pressed on this hand yet
        for (int i = 0; i < this.digitalData().size(); i++) {
            if (this.isForCurrentHand(i) && this.digitalData().get(i).activeOrigin != 0L) {
                return this.digitalData().get(i).activeOrigin;
            }
        }
        return 0L;
    }

    //Multi-binds are a bit messy
    @Override
    public float getAxis1D(boolean delta) {
        for (int i = 0; i < this.analogData().size(); i++) {
            if (!this.isForCurrentHand(i)) {
                continue;
            }
            AnalogData data = this.analogData().get(i);
            if (delta) {
                if (Math.abs(data.deltaX) > 0.0f) {
                    this.activeAction = i;
                    return data.deltaX;
                }
            } else {
                if (Math.abs(data.x) > 0.0f) {
                    this.activeAction = i;
                    return data.x;
                }
            }
        }
        return 0;
    }

    @Override
    public float getAxis1DUseTracked() {
        if (this.currentlyInUse || this.isEnabled()) {
            float axis = this.getAxis1D(false);
            this.currentlyInUse = axis != 0.0F;
            return axis;
        } else {
            return 0.0F;
        }
    }

    //Multi-binds are a bit messy
    @Override
    public Vector2fc getAxis2D(boolean delta) {
        for (int i = 0; i < this.analogData().size(); i++) {
            if (!this.isForCurrentHand(i)) {
                continue;
            }
            AnalogData data = this.analogData().get(i);
            if (delta) {
                if (Math.abs(data.deltaX) > 0.0f || Math.abs(data.deltaY) > 0.0f) {
                    this.activeAction = i;
                    return new Vector2f(data.deltaX, data.deltaY);
                }
            } else {
                if (Math.abs(data.x) > 0.0f || Math.abs(data.y) > 0.0f) {
                    this.activeAction = i;
                    return new Vector2f(data.x, data.y);
                }
            }
        }
        return new Vector2f();
    }

    @Override
    public Vector2fc getAxis2DUseTracked() {
        if (this.currentlyInUse || this.isEnabled()) {
            Vector2fc axis = this.getAxis2D(false);
            this.currentlyInUse = axis.x() != 0.0F || axis.y() != 0.0F;
            return axis;
        } else {
            return new Vector2f();
        }
    }

    public static class AnalogData {
        public float x;
        public float y;
        public float deltaX;
        public float deltaY;
        public boolean isChanged;
        public boolean isActive;
        public long activeOrigin;
    }

    public static class DigitalData {
        public boolean state;
        public boolean isChanged;
        public boolean isActive;
        public long lastChange;
        public boolean longPress;
        public boolean toggle;
        public boolean doublePress;
        public boolean hold;
        public long activeOrigin;
        public ActionType type;
        public ControllerType hand;
    }
}
