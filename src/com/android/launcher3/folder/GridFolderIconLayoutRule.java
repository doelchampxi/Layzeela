package com.android.launcher3.folder;

/**
 * Layzee: folder preview rule that lays out up to nine items in a 3x3 grid,
 * like One UI, instead of the classic circular arrangement of four.
 * Items are drawn at a fixed size in reading order; items beyond the ninth
 * collapse to the center, mirroring the classic rule's contract.
 */
public class GridFolderIconLayoutRule extends ClippedFolderIconLayoutRule {

    private static final int GRID_COLUMNS = 3;
    private static final int MAX_GRID_ITEMS = GRID_COLUMNS * GRID_COLUMNS;

    // Fraction of the available space each preview item is drawn at. A grid
    // cell is 1/3 of the space, so 0.28 leaves a small gap around each item.
    private static final float GRID_ITEM_SCALE = 0.28f;

    // Layzee: the 3x3 block only fills this fraction of the folder icon and
    // is centered in it, like One UI. At full size the corner items spilled
    // past the folder's rounded shape.
    private static final float GRID_SPACE_FACTOR = 0.76f;

    private final float[] mGridTmpPoint = new float[2];

    @Override
    public int getMaxItemsInPreview() {
        return MAX_GRID_ITEMS;
    }

    @Override
    public float scaleForItem(int numItems, int page) {
        return GRID_ITEM_SCALE * GRID_SPACE_FACTOR * mBaselineIconScale;
    }

    private void getGridCellPosition(int row, int col, float[] result) {
        float totalScale = scaleForItem(0, 0);
        float cell = (mAvailableSpace * GRID_SPACE_FACTOR) / GRID_COLUMNS;
        float offset = (mAvailableSpace - mAvailableSpace * GRID_SPACE_FACTOR) / 2;
        float halfIconSize = (mIconSize * totalScale) / 2;
        result[0] = offset + (col + 0.5f) * cell - halfIconSize;
        result[1] = offset + (row + 0.5f) * cell - halfIconSize;
    }

    @Override
    public PreviewItemDrawingParams computePreviewItemDrawingParams(int index, int curNumItems,
            PreviewItemDrawingParams params) {
        float totalScale = scaleForItem(curNumItems, 0);
        float transX;
        float transY;

        if (index == EXIT_INDEX) {
            // Just right of the top row, mirroring the classic exit anchor.
            getGridCellPosition(0, GRID_COLUMNS, mGridTmpPoint);
        } else if (index == ENTER_INDEX) {
            // Just right of the middle row, mirroring the classic enter anchor.
            getGridCellPosition(1, GRID_COLUMNS, mGridTmpPoint);
        } else if (index >= MAX_GRID_ITEMS) {
            // Items beyond those displayed in the preview are animated to the center
            mGridTmpPoint[0] = mGridTmpPoint[1] =
                    mAvailableSpace / 2 - (mIconSize * totalScale) / 2;
        } else {
            int row = index / GRID_COLUMNS;
            int col = index % GRID_COLUMNS;
            if (mIsRtl) {
                col = GRID_COLUMNS - 1 - col;
            }
            getGridCellPosition(row, col, mGridTmpPoint);
        }

        transX = mGridTmpPoint[0];
        transY = mGridTmpPoint[1];

        if (params == null) {
            params = new PreviewItemDrawingParams(transX, transY, totalScale);
        } else {
            params.update(transX, transY, totalScale);
        }
        return params;
    }

    @Override
    public PreviewItemDrawingParams computeSpringAnimationItemParams(int index,
            int numItemsInPage, int page, PreviewItemDrawingParams params) {
        // Always animate along the preview grid, extended below the tile for
        // items beyond the ninth. Delegating larger pages to the classic
        // rule positioned them on the 2x2 quadrant spacing instead, so only
        // four items landed inside the tile when the folder closed and the
        // preview popped from four icons to nine.
        int row = index / GRID_COLUMNS;
        int col = index % GRID_COLUMNS;
        if (mIsRtl) {
            col = GRID_COLUMNS - 1 - col;
        }
        getGridCellPosition(row, col, mGridTmpPoint);
        float totalScale = scaleForItem(numItemsInPage, page);
        if (params == null) {
            params = new PreviewItemDrawingParams(
                    mGridTmpPoint[0], mGridTmpPoint[1], totalScale);
        } else {
            params.update(mGridTmpPoint[0], mGridTmpPoint[1], totalScale);
        }
        return params;
    }
}
