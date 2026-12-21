# Mochi V2 (Awakened Dough Fruit) - Fabric 1.21.11

## Build
```
./gradlew build        # Windows: gradlew.bat build
```
File jar: `build/libs/mochi-v2-mod-1.21.11-0.3.0.jar` (bỏ file `-sources`). Thả vào `mods/` cùng Fabric API 0.141.1+1.21.11.
Chạy thử trong IDE: `./gradlew runClient`. Cần JDK 21.

## Đã có
**Giai đoạn 1:** vật phẩm (chuột phải để ăn, lưu vĩnh viễn), `/mochi give|clear|reset [người chơi]`, 5 phím Z X C V F,
HUD bên phải, passive Elemental Reflex (né đòn cận chiến).

**Giai đoạn 2 (bản này):**
- **M1 Unstoppable Donuts** (chuột trái, tay không, không nhắm vào block): combo 3 nhịp, donut 3D + cánh tay Haki tới 15 block,
  vũng bột dưới đất, finisher 2 donut + sóng áp lực.
- **Z Missile Jab**: giữ để tụ lực (tối đa 1.2s, thả sớm được), khối cầu bột bám tay, thả để bắn đạn đấm; nổ cầu lửa 3D
  + khói + vũng bột văng, cháy ngắn, hất văng, không phá block.
- **X Pastry River**: hồ bột lan ra phía trước -> vòm sóng bột (Hit 1 + làm chậm cực mạnh + giữ chân)
  -> cụm gai bột trắng (đầu sẫm màu) đâm lên từ vũng mochi dưới chân mỗi mục tiêu, bột văng tung tóe, sóng áp lực (Hit 2 hất tung).

**Giai đoạn 3:**
- **F Scorching Donut**: giữ F để biến thành bánh xe donut trắng gắn gai đen-xám và lăn theo hướng nhìn (tối đa 3.5s, hồi 5s).
  Leo mượt bậc 1 block, chạy trên mặt nước không chìm, bụi đổi màu theo block bên dưới, hai dải bọt trắng hai bên khi trên nước,
  cán qua mob/người chơi gây sát thương nhẹ và hất sang hai bên. Người khác cũng nhìn thấy bánh xe.
- Mixin `EntityRenderManagerMixin`: thay model người chơi (kể cả giáp, đồ cầm tay) bằng bánh xe khi đang lăn.
- C và V vẫn là `StubSkill` (giai đoạn 4-5).

## Cấu trúc
```
src/main/java/com/mochiv2/
  entity/    MochiFxEntity (một entity hiệu ứng cho mọi loại), MochiEntities
  skill/     Skill, SkillRegistry, MochiState, MochiAbility, M1Combo, MissileJabSkill, PastryRiverSkill,
             MissileBlast, ActiveTask (chuỗi sự kiện theo tick), AimUtil, Combat, Fx
  network/   SkillInputPayload, M1Payload (C2S); StateSyncPayload, DodgePayload (S2C)
src/client/java/com/mochiv2/client/
  MochiHud, MochiKeys, MochiM1, ClientMochiState, ClientNetworking
  render/    WheelModel (bánh xe gai), Meshes (sinh mesh thủ tục, không phụ thuộc API), FxModels (mesh từng loại hiệu ứng),
             VertexSink (cầu nối duy nhất tới VertexConsumer), MochiFxRenderer, MochiFxRenderState
```

## Chưa làm / hạn chế hiện tại
- Khi lăn, tay nhân vật ở góc nhìn thứ nhất vẫn hiện (chỉ model ngoài người được thay).
- Chưa có Camera Shake và tư thế gồng/cúi của nhân vật (cần Mixin, làm ở giai đoạn 3-4 cùng Mixin ẩn model người chơi).
- Cánh tay Haki hiện không bám theo người chơi nếu họ di chuyển sau khi đánh (donut đứng yên tại chỗ xuất hiện).
- Bản này chưa được biên dịch thử. Toàn bộ tên class/method đã đối chiếu với mapping Yarn 1.21.11 và mã nguồn
  Fabric API 0.141.1, cú pháp đã kiểm tra, nhưng lỗi kiểu dữ liệu/generics vẫn có thể còn.

## Nếu build báo lỗi, xem trước các chỗ này
0. `mixin/client/EntityRenderManagerMixin` (nếu game báo lỗi mixin lúc khởi động) và `MochiRollClient` (vận tốc lăn)
1. `MochiFxRenderer` / `FxModels` / `VertexSink`: hệ render mới của 1.21.9+ (render state, `submitCustom`)
2. `MochiFxEntity`: các hàm bắt buộc override (`initDataTracker`, `readCustomData`, `writeCustomData`, `damage`)
3. `MochiKeys`: constructor `KeyBinding` 5 tham số
4. `MochiAttachments`: `AttachmentRegistry.create`
5. `MochiUtil`: `world.playSound` và `getEntityWorld()`
