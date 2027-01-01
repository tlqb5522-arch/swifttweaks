# Swift Tweaks

Nhiều tiện ích nhỏ trong một mod cho Minecraft Java 26.3 (nhánh `26.3`) và 26.4 (nhánh `26.4`), Fabric.
Mỗi mục bật tắt riêng: bấm nút cấu hình trong Mod Menu, hoặc sửa `config/swifttweaks.json`.
Còn cài mod làm việc tương tự thì mục đó tự nghỉ.

| Khóa | Mục | Việc làm |
|---|---|---|
| `rightClickHarvest` | Thu hoạch chuột phải | Bấm chuột phải vào cây chín để hái rồi trồng lại ngay, thỉnh thoảng được 1 điểm kinh nghiệm (`harvestXpPercent` 50). |
| `campfireHeals` | Lửa trại hồi máu | Người chơi, thú và bạn đồng hành đứng gần Lửa trại đang cháy được hồi máu dần. |
| `campfireRepelsMonsters` | Lửa trại xua quái | Quái không tự sinh ra trong 48 khối quanh Lửa trại đang cháy. Trong 12 khối là vùng an toàn: quái vào thì cháy và bỏ chạy, quái ở ngoài không nhắm vào bạn trừ khi bạn đánh nó. |
| `anvilRepair` | Vá Cái đe | Cầm Thỏi sắt bấm vào Cái đe nứt để vá một nấc. |
| `cheapAnvil` | Đe tốn ít kinh nghiệm | Sửa, đổi tên, ghép phù phép ở Cái đe chỉ tốn 1 đến 3 cấp, không còn "Quá đắt!". |
| `grindToBook` | Tách phù phép ra sách | Đá mài: món có phù phép + Sách thì chuyển hết phù phép sang sách, món đồ vẫn còn. Sách phù phép + Sách thì tách phù phép đầu tiên ra. |
| `grindCurses` | Xóa lời nguyền | Đá mài: món bị nguyền + Mảnh thạch anh tím thì mất lời nguyền, phù phép khác giữ nguyên. Đồ đang mặc không cởi được thì khom người, cầm Mảnh thạch anh tím bấm vào Đá mài. |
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
| `safeFarmland` | Ruộng không bị giẫm nát | Người, thú, quái nhảy lên Đất ruộng cũng không làm hỏng ruộng. |
| `selfPlanting` | Cây non tự bén rễ | Cây non rơi trên đất 30 giây không ai nhặt thì tự trồng xuống. |
| `dropLadder` | Nối thang | Cầm Thang bấm vào Thang để nối thêm một bậc xuống dưới; hết chỗ thì nối lên trên. |
| `pathSpeed` | Đường mòn đi nhanh | Đi trên Đường mòn nhanh hơn 20%. |
| `doubleDoors` | Cửa đôi | Mở một cánh thì cánh kia mở theo. Khom người thì chỉ mở một cánh. |
| `voidTotem` | Vật tổ cứu ở hư không | Cầm Vật tổ bất tử mà rơi xuống hư không thì được đưa về chỗ đứng an toàn gần nhất. |
| `sleepHeals` | Ngủ hồi sức | Ngủ đủ giấc thì đầy máu và hết hiệu ứng xấu. |
| `voidTrident` | Loyalty ở hư không | Đinh ba có Loyalty rơi xuống hư không vẫn quay về. |
| `bottleExperience` | Đóng lọ kinh nghiệm | Cầm Lọ thủy tinh bấm vào Bàn phù phép, tốn 8 điểm mỗi lọ. Khom người thì đóng cả chồng. |
| `handRefill` | Tự lấy đồ thay | Dùng hết hoặc làm vỡ món đang cầm thì món cùng loại trong túi tự ra tay. |
| `cutThrough` | Chém xuyên cỏ | Đánh xuyên qua cỏ, hoa, cây trồng để trúng con đứng sau. |
| `lazyMobs` | Quái ở xa bớt việc | Quái, thú cách bạn hơn 48 khối chỉ suy nghĩ một phần tư số nhịp. Trừ dân làng, thú nuôi, con có tên, trùm. |
| `itemMerging` | Gộp đồ rơi | Đồ rơi cách nhau 1,5 khối đã gộp thành một chồng, đỡ nặng máy khi đào mạch hay đổ cây. |
| `arrowCleanup` | Dọn mũi tên | Mũi tên không nhặt được biến mất sau 10 giây thay vì 60. |
| `loadGuard` | Tự giảm tải | Lúc máy đuối thì quái sinh ít lại và quái ở xa nghỉ sớm hơn, tới khi máy hồi. |
| `treasureFix` | Vá rương Mine Treasure | Có Mine Treasure: hai kho báu rơi cùng một ô thì mỗi cái một chỗ, không còn rương bậc cao sai hình, không mở được, không biến mất. Bạn đồng hành đào cũng ra kho báu. |
| `newTreasures` | Rương kho báu quần xã mới | Có Mine Treasure: Hang động lưu huỳnh, Rừng lốm đốm, Khu vườn nhợt nhạt, Rừng núi anh đào, Hang động băng (26.4) có rương riêng, đủ bốn bậc, mỗi nơi một món đồ riêng; mở sổ "Mine Treasure" là có thêm trang ghi từng rương có gì. Phần thưởng sinh bằng `tools/treasures.py`. Đổi xong phải mở lại game. |
| `subtitlesAbove` | Phụ đề không che thanh đói | Cửa sổ nhỏ mà khung phụ đề âm thanh đè lên thanh đói, thanh nước thì khung tự dời lên trên. |
| `hudSaver` | Đỡ tải giao diện | Lúc đang chơi, thanh đồ, máu, bản đồ nhỏ… dựng lại khoảng 30 lần mỗi giây thay vì mỗi khung hình. Các màn hình mở lên thì như thường. |
| `villageBooks` | Sách theo vùng | Thủ thư mỗi vùng bán sách phù phép riêng; Thủ thư bậc thầy luôn có đặc sản của vùng ở cấp cao nhất. Thỉnh thoảng có sách vùng khác, giá gấp đôi. Đổi xong phải mở lại game; dân làng đã giao dịch thì giữ nguyên. |
| `gardenBuyers` | Nông dân mua cây của Garden | Có Garden Delight: Nông dân mỗi vùng mua ba loại nông sản hợp với vùng đó. Đổi xong phải mở lại game. |
| `moreVillages` | Thêm làng rừng nhiệt đới, đầm lầy | Có Repurposed Structures: làng ở rừng nhiệt đới và đầm lầy dày hơn hẳn, chỉ ở vùng đất chưa khám phá. Đổi xong phải mở lại game. |
| `enchantmentDescriptions` | Mô tả phù phép | Dưới tên mỗi phù phép có một dòng nói nó làm gì. |
| `zoom` | Phóng to | Giữ phím C để nhìn gần lại, lăn chuột trong lúc giữ để chỉnh thêm. Đổi phím trong phần Điều khiển. |
| `inventoryMouse` | Kéo chuột trong túi | Giữ chuột phải kéo qua các ô để thả từng món. Giữ Shift + chuột trái kéo qua để chuyển nhanh. Nhấc một chồng rồi kéo qua ô cùng loại để gom. Lăn chuột trên một ô để đưa từng món qua lại. |
| `orbMerging` | Gộp kinh nghiệm | Các quả cầu kinh nghiệm gần nhau gộp làm một, chạm vào là nhận hết, đỡ giật khi giết cả đàn quái. |
| `fastJoin` | Vào thế giới nhanh | Chỉ chờ vùng sát người chơi nạp xong là cho vào, phần còn lại nạp tiếp lúc đã ở trong. |
| `glowingTorchflower` | Hoa đuốc tỏa sáng | Hoa đuốc và Chậu hoa đuốc phát sáng, Cây hoa đuốc sáng dần khi lớn. Bật tắt thì phải mở lại game. |
| `craftingStays` | Bàn chế tạo giữ đồ | Đóng Bàn chế tạo thì đồ đang bày ở lại trên bàn và hiện ra cho thấy, mở lại là làm tiếp. Phá bàn thì đồ rơi ra. |
| `foodHints` | Chỉ số đồ ăn | Chú thích đồ ăn ghi hồi bao nhiêu. Thanh đói có viền vàng là độ no bụng; cầm đồ ăn thì phần sẽ được thêm nhấp nháy trên thanh đói và thanh máu. |
| `wideAdvancements` | Màn hình tiến trình rộng | Màn hình tiến trình nở theo màn hình, chứa được nhiều thẻ hơn. Trỏ vào tiến trình cần làm nhiều việc thì hiện danh sách việc còn thiếu. |
| `moreParticles` | Thêm hạt cho cảnh vật | Mưa làm gợn nước, quặng quý và giáp vàng, kim cương lấp lánh, Slime văng nhớt, đánh trúng thì văng xương, lông. |

Thêm trong file cấu hình: `campfireHealRadius` (12), `campfireRepelRadius` (48), `campfireGuardRadius` (12), `portalSpreadRadius` (12), `anvilMaxLevels` (3), `grindMaxLevels` (3), `pathSpeedPercent` (20), `selfPlantingSeconds` (30), `lazyMobRange` (48), `itemMergeRadius` (1.5).

Ở 26.3, `allMobLoot` tắt sẵn. Chơi mạng: các mục về luật chơi theo cấu hình của máy chủ.

## Dân làng (`tools/villages.py` sinh dữ liệu)

| Vùng | Sách thường | Đặc sản của Thủ thư bậc thầy | Nông dân mua |
|---|---|---|---|
| Đồng bằng | Punch, Smite, Bane of Arthropods, Density, Breach | Protection IV | đậu xanh, hành lá, đậu đũa |
| Sa mạc | Fire Protection, Thorns, Infinity, Quick Charge, Piercing, Multishot | Efficiency V | vừng, thanh long, sắn |
| Xavan | Knockback, Sweeping Edge, Lunge, Backstabbing | Sharpness V | mía tím, ổi, bầu |
| Rừng taiga | Blast Protection, Fire Aspect, Flame, Channeling | Fortune III | dâu tây, cải xanh, lá chè |
| Vùng tuyết | Aqua Affinity, Looting, Frost Walker, Luck of the Sea, Lure | Silk Touch | cải xoăn, củ cải trắng, cải xanh |
| Rừng nhiệt đới | Feather Falling, Projectile Protection, Power, Poaching | Unbreaking III | chuối, nghệ, mít |
| Đầm lầy | Depth Strider, Respiration, Loyalty, Impaling, Riptide | Mending | rau muống, củ sen, khoai môn |

Phù phép của mod mới thêm vào thì ghi thêm vào `COMMON` trong script, không thì Thủ thư không bán.

Làng rừng nhiệt đới và đầm lầy dùng cách đặt riêng `swifttweaks:one_per_area`: mỗi ô 40 chunk có quần xã đó thì được đúng một làng, cách làng khác ít nhất 8 chunk. Đo trên ba thế giới 26.4: làng gần nhất cách trung bình 1.000–2.600 khối.

Mã viết mới, giấy phép [MIT](LICENSE).
