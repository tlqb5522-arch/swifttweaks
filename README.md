# Swift Tweaks

Nhiều tiện ích nhỏ trong một mod cho Minecraft Java 26.3 (nhánh `26.3`) và 26.4 (nhánh `26.4`), Fabric.
Mỗi mục bật tắt riêng: bấm nút cấu hình trong Mod Menu, hoặc sửa `config/swifttweaks.json`.
Còn cài mod làm việc tương tự thì mục đó tự nghỉ.

| Khóa | Mục | Việc làm |
|---|---|---|
| `rightClickHarvest` | Thu hoạch chuột phải | Bấm chuột phải vào cây chín để hái rồi trồng lại ngay. |
| `campfireHeals` | Lửa trại hồi máu | Người chơi, thú và bạn đồng hành đứng gần Lửa trại đang cháy được hồi máu dần. |
| `campfireRepelsMonsters` | Lửa trại xua quái | Quái không tự sinh ra gần Lửa trại đang cháy; quái đứng sát lúc đặt thì bốc cháy. |
| `anvilRepair` | Vá Cái đe | Cầm Thỏi sắt bấm vào Cái đe nứt để vá một nấc. |
| `cheapAnvil` | Đe tốn ít kinh nghiệm | Sửa, đổi tên, ghép phù phép ở Cái đe chỉ tốn 1 đến 3 cấp, không còn "Quá đắt!". |
| `protectionsTogether` | Ghép phù phép giáp | Protection, Fire Protection, Blast Protection, Projectile Protection ở chung được trên một món giáp. |
| `swordEnchantmentsTogether` | Ghép phù phép kiếm | Sharpness, Smite, Bane of Arthropods ở chung được trên một vũ khí. |
| `infinityWithMending` | Infinity + Mending | Cung có được cả hai phù phép này. |
| `portalSpread` | Cổng Nether lan ra | Đất, cát, sỏi quanh Cổng Nether từ từ hóa thành khối của Nether. |
| `calmChickens` | Gà thôi đẻ lung tung | Gà không tự đẻ trứng; cho sinh sản thì được cả gà con lẫn trứng. |
| `allMobLoot` | Quái rơi đủ đồ | Mỗi con rơi mọi món nó có thể rơi, kể cả món hiếm. |
| `rawNetherGold` | Vàng thô ở Nether | Quặng vàng Nether rơi Vàng thô thay vì Hạt vàng. |
| `durabilityNumbers` | Số độ bền | Hiện độ bền còn lại ngay trên ô vật phẩm. |
| `durabilityTooltip` | Độ bền trong chú thích | Thêm dòng độ bền khi rê chuột vào vật phẩm. |
| `armorHud` | Khung giáp | Hiện giáp đang mặc cạnh thanh công cụ, sắp hỏng thì nhấp nháy đỏ. |

Thêm trong file cấu hình: `campfireHealRadius` (12), `campfireRepelRadius` (48), `portalSpreadRadius` (12), `anvilMaxLevels` (3).

Ở 26.3, `allMobLoot` tắt sẵn. Chơi mạng: các mục về luật chơi theo cấu hình của máy chủ.

Mã viết mới, giấy phép [MIT](LICENSE).
