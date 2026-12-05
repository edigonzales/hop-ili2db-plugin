package ch.so.agi.ili2db.hop.transform;

import ch.so.agi.ili2db.core.Ili2dbFlavor;
import ch.so.agi.ili2db.core.Ili2dbOptionCatalog;
import ch.so.agi.ili2db.core.Ili2dbOptionCodec;
import ch.so.agi.ili2db.core.Ili2dbOptionDefinition;
import ch.so.agi.ili2db.core.Ili2dbOptionEntry;
import ch.so.agi.hop.commons.core.ValueOrField;
import ch.so.agi.hop.commons.ui.EditorKind;
import ch.so.agi.hop.commons.ui.ValueOrFieldControl;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.apache.hop.core.database.DatabaseMeta;
import org.apache.hop.core.exception.HopTransformException;
import org.apache.hop.core.util.Utils;
import org.apache.hop.core.variables.IVariables;
import org.apache.hop.i18n.BaseMessages;
import org.apache.hop.pipeline.PipelineMeta;
import org.apache.hop.ui.core.PropsUi;
import org.apache.hop.ui.core.dialog.BaseDialog;
import org.apache.hop.ui.core.gui.WindowProperty;
import org.apache.hop.ui.core.widget.ColumnInfo;
import org.apache.hop.ui.core.widget.ComboVar;
import org.apache.hop.ui.core.widget.MetaSelectionLine;
import org.apache.hop.ui.core.widget.TableView;
import org.apache.hop.ui.core.widget.TextVar;
import org.apache.hop.ui.pipeline.transform.BaseTransformDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.FormAttachment;
import org.eclipse.swt.layout.FormData;
import org.eclipse.swt.layout.FormLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.DirectoryDialog;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.TableItem;
import org.eclipse.swt.widgets.Text;

public class Ili2dbDialog extends BaseTransformDialog {

  private static final Class<?> PKG = Ili2dbMeta.class;

  private final Ili2dbMeta input;

  private ComboVar wFlavor;
  private ComboVar wFunction;
  private MetaSelectionLine<DatabaseMeta> wConnection;
  private ValueOrFieldControl wGpkgTarget;
  private TextVar wSchemaName;

  private ValueOrFieldControl wImportSource;

  private TextVar wModelName;
  private TextVar wModelDir;
  private TextVar wDefaultSrsCode;
  private Button wImplicitSchemaImport;
  private Button wStrokeArcs;
  private Button wNameByTopic;
  private Button wDisableValidation;
  private Button wFailOnError;

  private TableView wOptions;

  private ValueOrFieldControl wDataset;

  private Text wOutputConnectionField;
  private Text wOutputTargetFileField;
  private Text wOutputDatabaseSchemaField;
  private Button wCreateLogFile;
  private TextVar wLogDirectory;
  private Button wbLogDirectory;
  private Text wOutputLogFilePathField;

  public Ili2dbDialog(
      Shell parent, IVariables variables, Ili2dbMeta transformMeta, PipelineMeta pipelineMeta) {
    super(parent, variables, transformMeta, pipelineMeta);
    this.input = transformMeta;
  }

  @Override
  public String open() {
    Shell parent = getParent();

    shell = new Shell(parent, SWT.DIALOG_TRIM | SWT.RESIZE | SWT.MIN | SWT.MAX);
    shell.setMinimumSize(900, 680);
    shell.setSize(980, 760);
    PropsUi.setLook(shell);
    setShellImage(shell, input);

    changed = input.hasChanged();

    FormLayout formLayout = new FormLayout();
    formLayout.marginWidth = PropsUi.getFormMargin();
    formLayout.marginHeight = PropsUi.getFormMargin();
    shell.setLayout(formLayout);
    shell.setText(BaseMessages.getString(PKG, "Ili2dbDialog.Shell.Title"));
    normalizeStoredWindowSize();

    int margin = PropsUi.getMargin();

    wlTransformName = new Label(shell, SWT.RIGHT);
    wlTransformName.setText(BaseMessages.getString(PKG, "System.TransformName.Label"));
    wlTransformName.setToolTipText(BaseMessages.getString(PKG, "System.TransformName.Tooltip"));
    PropsUi.setLook(wlTransformName);
    fdlTransformName = new FormData();
    fdlTransformName.left = new FormAttachment(0, 0);
    fdlTransformName.right = new FormAttachment(props.getMiddlePct(), -margin);
    fdlTransformName.top = new FormAttachment(0, margin);
    wlTransformName.setLayoutData(fdlTransformName);

    wTransformName = new Text(shell, SWT.SINGLE | SWT.LEFT | SWT.BORDER);
    wTransformName.setText(transformName);
    PropsUi.setLook(wTransformName);
    wTransformName.addModifyListener(e -> input.setChanged());
    fdTransformName = new FormData();
    fdTransformName.left = new FormAttachment(props.getMiddlePct(), 0);
    fdTransformName.right = new FormAttachment(100, 0);
    fdTransformName.top = new FormAttachment(0, margin);
    wTransformName.setLayoutData(fdTransformName);

    Button wOk = new Button(shell, SWT.PUSH);
    wOk.setText(BaseMessages.getString(PKG, "System.Button.OK"));
    Button wCancel = new Button(shell, SWT.PUSH);
    wCancel.setText(BaseMessages.getString(PKG, "System.Button.Cancel"));

    setButtonPositions(new Button[] {wOk, wCancel}, margin, null);

    CTabFolder tabFolder = new CTabFolder(shell, SWT.BORDER);
    PropsUi.setLook(tabFolder);
    tabFolder.setSimple(false);
    tabFolder.setUnselectedCloseVisible(false);

    FormData fdTabs = new FormData();
    fdTabs.left = new FormAttachment(0, 0);
    fdTabs.top = new FormAttachment(wTransformName, margin * 2);
    fdTabs.right = new FormAttachment(100, 0);
    fdTabs.bottom = new FormAttachment(wOk, -margin * 2);
    tabFolder.setLayoutData(fdTabs);

    createMainTab(tabFolder);
    createOptionsTab(tabFolder);
    createDatasetTab(tabFolder);
    createOutputTab(tabFolder);
    tabFolder.setSelection(0);

    wOk.addListener(SWT.Selection, e -> ok());
    wCancel.addListener(SWT.Selection, e -> cancel());

    getData();
    enableDisableControls();
    input.setChanged(changed);

    openWithFixedShellSize(980, 760);

    return transformName;
  }

  private void createMainTab(CTabFolder tabFolder) {
    CTabItem mainTab = new CTabItem(tabFolder, SWT.NONE);
    mainTab.setText(BaseMessages.getString(PKG, "Ili2dbDialog.Tab.Main"));

    Composite mainComposite = new Composite(tabFolder, SWT.NONE);
    PropsUi.setLook(mainComposite);
    FormLayout layout = new FormLayout();
    layout.marginWidth = PropsUi.getFormMargin();
    layout.marginHeight = PropsUi.getFormMargin();
    mainComposite.setLayout(layout);

    Control lastControl = null;

    wFlavor = new ComboVar(variables, mainComposite, SWT.SINGLE | SWT.LEFT | SWT.BORDER);
    wFlavor.add("ILI2GPKG");
    wFlavor.add("ILI2PG");
    wFlavor.addModifyListener(
        e -> {
          input.setChanged();
          enableDisableControls();
          refreshOptionsTable();
        });
    placeControl(
        mainComposite, BaseMessages.getString(PKG, "Ili2dbDialog.Flavor.Label"), wFlavor, lastControl);
    lastControl = wFlavor;

    wFunction = new ComboVar(variables, mainComposite, SWT.SINGLE | SWT.LEFT | SWT.BORDER);
    wFunction.add("SCHEMA_IMPORT");
    wFunction.add("IMPORT");
    wFunction.add("REPLACE");
    wFunction.add("UPDATE");
    wFunction.add("VALIDATE");
    wFunction.addModifyListener(
        e -> {
          input.setChanged();
          enableDisableControls();
        });
    placeControl(
        mainComposite,
        BaseMessages.getString(PKG, "Ili2dbDialog.Function.Label"),
        wFunction,
        lastControl);
    lastControl = wFunction;

    wConnection =
        addConnectionLine(
            mainComposite,
            lastControl,
            input.getConnectionName(),
            e -> {
              input.setChanged();
            });
    lastControl = wConnection;

    Composite gpkgRow = createRow(mainComposite, lastControl);
    wGpkgTarget = createValueInput(
        gpkgRow,
        BaseMessages.getString(PKG, "Ili2dbDialog.GpkgTarget.Label"),
        EditorKind.FILE_SAVE, "*.gpkg", "*.*");
    lastControl = gpkgRow;

    wSchemaName = new TextVar(variables, mainComposite, SWT.SINGLE | SWT.LEFT | SWT.BORDER);
    wSchemaName.addModifyListener(e -> input.setChanged());
    placeControl(
        mainComposite,
        BaseMessages.getString(PKG, "Ili2dbDialog.SchemaName.Label"),
        wSchemaName,
        lastControl);
    lastControl = wSchemaName;

    Composite importRow = createRow(mainComposite, lastControl);
    wImportSource = createValueInput(
        importRow,
        BaseMessages.getString(PKG, "Ili2dbDialog.ImportFilePath.Label"),
        EditorKind.FILE_OPEN, "*.xtf", "*.xml", "*.itf", "*.*");
    lastControl = importRow;

    wModelName = new TextVar(variables, mainComposite, SWT.SINGLE | SWT.LEFT | SWT.BORDER);
    wModelName.addModifyListener(e -> input.setChanged());
    placeControl(
        mainComposite,
        BaseMessages.getString(PKG, "Ili2dbDialog.ModelName.Label"),
        wModelName,
        lastControl);
    lastControl = wModelName;

    wModelDir = new TextVar(variables, mainComposite, SWT.SINGLE | SWT.LEFT | SWT.BORDER);
    wModelDir.addModifyListener(e -> input.setChanged());
    placeControl(
        mainComposite,
        BaseMessages.getString(PKG, "Ili2dbDialog.ModelDir.Label"),
        wModelDir,
        lastControl);
    lastControl = wModelDir;

    wDefaultSrsCode = new TextVar(variables, mainComposite, SWT.SINGLE | SWT.LEFT | SWT.BORDER);
    wDefaultSrsCode.addModifyListener(e -> input.setChanged());
    placeControl(
        mainComposite,
        BaseMessages.getString(PKG, "Ili2dbDialog.DefaultSrsCode.Label"),
        wDefaultSrsCode,
        lastControl);
    lastControl = wDefaultSrsCode;

    wImplicitSchemaImport = new Button(mainComposite, SWT.CHECK);
    wImplicitSchemaImport.addListener(SWT.Selection, e -> input.setChanged());
    placeControl(
        mainComposite,
        BaseMessages.getString(PKG, "Ili2dbDialog.ImplicitSchemaImport.Label"),
        wImplicitSchemaImport,
        lastControl);
    lastControl = wImplicitSchemaImport;

    wStrokeArcs = new Button(mainComposite, SWT.CHECK);
    wStrokeArcs.addListener(SWT.Selection, e -> input.setChanged());
    placeControl(
        mainComposite,
        BaseMessages.getString(PKG, "Ili2dbDialog.StrokeArcs.Label"),
        wStrokeArcs,
        lastControl);
    lastControl = wStrokeArcs;

    wNameByTopic = new Button(mainComposite, SWT.CHECK);
    wNameByTopic.addListener(SWT.Selection, e -> input.setChanged());
    placeControl(
        mainComposite,
        BaseMessages.getString(PKG, "Ili2dbDialog.NameByTopic.Label"),
        wNameByTopic,
        lastControl);
    lastControl = wNameByTopic;

    wDisableValidation = new Button(mainComposite, SWT.CHECK);
    wDisableValidation.addListener(SWT.Selection, e -> input.setChanged());
    placeControl(
        mainComposite,
        BaseMessages.getString(PKG, "Ili2dbDialog.DisableValidation.Label"),
        wDisableValidation,
        lastControl);
    lastControl = wDisableValidation;

    wFailOnError = new Button(mainComposite, SWT.CHECK);
    wFailOnError.addListener(SWT.Selection, e -> input.setChanged());
    placeControl(
        mainComposite,
        BaseMessages.getString(PKG, "Ili2dbDialog.FailOnError.Label"),
        wFailOnError,
        lastControl);

    mainTab.setControl(mainComposite);
  }

  private void createOptionsTab(CTabFolder tabFolder) {
    CTabItem optionsTab = new CTabItem(tabFolder, SWT.NONE);
    optionsTab.setText(BaseMessages.getString(PKG, "Ili2dbDialog.Tab.Options"));

    Composite optionsComposite = new Composite(tabFolder, SWT.NONE);
    PropsUi.setLook(optionsComposite);
    FormLayout layout = new FormLayout();
    layout.marginWidth = PropsUi.getFormMargin();
    layout.marginHeight = PropsUi.getFormMargin();
    optionsComposite.setLayout(layout);

    ColumnInfo[] columns = new ColumnInfo[5];
    columns[0] =
        new ColumnInfo(BaseMessages.getString(PKG, "Ili2dbDialog.Options.Column.Key"), ColumnInfo.COLUMN_TYPE_TEXT);
    columns[0].setReadOnly(true);

    columns[1] =
        new ColumnInfo(
            BaseMessages.getString(PKG, "Ili2dbDialog.Options.Column.Active"),
            ColumnInfo.COLUMN_TYPE_CCOMBO,
            new String[] {"Y", "N"});

    columns[2] =
        new ColumnInfo(
            BaseMessages.getString(PKG, "Ili2dbDialog.Options.Column.Value"),
            ColumnInfo.COLUMN_TYPE_TEXT);

    columns[3] =
        new ColumnInfo(
            BaseMessages.getString(PKG, "Ili2dbDialog.Options.Column.Type"),
            ColumnInfo.COLUMN_TYPE_TEXT);
    columns[3].setReadOnly(true);

    columns[4] =
        new ColumnInfo(
            BaseMessages.getString(PKG, "Ili2dbDialog.Options.Column.Applicable"),
            ColumnInfo.COLUMN_TYPE_TEXT);
    columns[4].setReadOnly(true);

    wOptions =
        new TableView(
            variables,
            optionsComposite,
            SWT.BORDER | SWT.FULL_SELECTION | SWT.SINGLE,
            columns,
            12,
            e -> input.setChanged(),
            props);

    FormData fdOptions = new FormData();
    fdOptions.left = new FormAttachment(0, 0);
    fdOptions.top = new FormAttachment(0, 0);
    fdOptions.right = new FormAttachment(100, 0);
    fdOptions.bottom = new FormAttachment(100, 0);
    wOptions.setLayoutData(fdOptions);

    optionsTab.setControl(optionsComposite);
  }

  private void createDatasetTab(CTabFolder tabFolder) {
    CTabItem datasetTab = new CTabItem(tabFolder, SWT.NONE);
    datasetTab.setText(BaseMessages.getString(PKG, "Ili2dbDialog.Tab.Dataset"));

    Composite datasetComposite = new Composite(tabFolder, SWT.NONE);
    PropsUi.setLook(datasetComposite);
    FormLayout layout = new FormLayout();
    layout.marginWidth = PropsUi.getFormMargin();
    layout.marginHeight = PropsUi.getFormMargin();
    datasetComposite.setLayout(layout);

    Composite datasetRow = createRow(datasetComposite, null);
    wDataset = createValueInput(
        datasetRow,
        BaseMessages.getString(PKG, "Ili2dbDialog.DatasetName.Label"),
        EditorKind.TEXT);

    datasetTab.setControl(datasetComposite);
  }

  private void createOutputTab(CTabFolder tabFolder) {
    CTabItem outputTab = new CTabItem(tabFolder, SWT.NONE);
    outputTab.setText(BaseMessages.getString(PKG, "Ili2dbDialog.Tab.Output"));

    Composite outputComposite = new Composite(tabFolder, SWT.NONE);
    PropsUi.setLook(outputComposite);
    FormLayout layout = new FormLayout();
    layout.marginWidth = PropsUi.getFormMargin();
    layout.marginHeight = PropsUi.getFormMargin();
    outputComposite.setLayout(layout);

    Control lastControl = null;

    wOutputConnectionField = new Text(outputComposite, SWT.SINGLE | SWT.LEFT | SWT.BORDER);
    wOutputConnectionField.addModifyListener(e -> input.setChanged());
    placeControl(
        outputComposite,
        BaseMessages.getString(PKG, "Ili2dbDialog.OutputConnectionField.Label"),
        wOutputConnectionField,
        lastControl);
    lastControl = wOutputConnectionField;

    wOutputTargetFileField = new Text(outputComposite, SWT.SINGLE | SWT.LEFT | SWT.BORDER);
    wOutputTargetFileField.addModifyListener(e -> input.setChanged());
    placeControl(
        outputComposite,
        BaseMessages.getString(PKG, "Ili2dbDialog.OutputTargetFileField.Label"),
        wOutputTargetFileField,
        lastControl);
    lastControl = wOutputTargetFileField;

    wOutputDatabaseSchemaField = new Text(outputComposite, SWT.SINGLE | SWT.LEFT | SWT.BORDER);
    wOutputDatabaseSchemaField.addModifyListener(e -> input.setChanged());
    placeControl(
        outputComposite,
        BaseMessages.getString(PKG, "Ili2dbDialog.OutputDatabaseSchemaField.Label"),
        wOutputDatabaseSchemaField,
        lastControl);
    lastControl = wOutputDatabaseSchemaField;

    wCreateLogFile = new Button(outputComposite, SWT.CHECK);
    wCreateLogFile.addListener(
        SWT.Selection,
        e -> {
          input.setChanged();
          enableDisableControls();
        });
    placeControl(
        outputComposite,
        BaseMessages.getString(PKG, "Ili2dbDialog.CreateLogFile.Label"),
        wCreateLogFile,
        lastControl);
    lastControl = wCreateLogFile;

    Composite logDirectoryEditor =
        createRowEditor(
            outputComposite,
            BaseMessages.getString(PKG, "Ili2dbDialog.LogDirectory.Label"),
            lastControl, 2);
    wLogDirectory = new TextVar(variables, logDirectoryEditor, SWT.SINGLE | SWT.LEFT | SWT.BORDER);
    PropsUi.setLook(wLogDirectory);
    wLogDirectory.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, true));
    wLogDirectory.addModifyListener(e -> input.setChanged());
    wbLogDirectory = addBrowseButton(logDirectoryEditor, e -> browseDirectory(wLogDirectory));
    lastControl = logDirectoryEditor.getParent();

    wOutputLogFilePathField = new Text(outputComposite, SWT.SINGLE | SWT.LEFT | SWT.BORDER);
    wOutputLogFilePathField.addModifyListener(e -> input.setChanged());
    placeControl(
        outputComposite,
        BaseMessages.getString(PKG, "Ili2dbDialog.OutputLogFilePathField.Label"),
        wOutputLogFilePathField,
        lastControl);

    outputTab.setControl(outputComposite);
  }

  private void placeControl(Composite parent, String labelText, Control control, Control under) {
    int middle = props.getMiddlePct();
    int margin = PropsUi.getMargin();

    Label label = new Label(parent, SWT.RIGHT);
    label.setText(labelText);
    PropsUi.setLook(label);
    FormData fdLabel = new FormData();
    fdLabel.left = new FormAttachment(0, 0);
    fdLabel.right = new FormAttachment(middle, -margin);
    fdLabel.top = under == null ? new FormAttachment(0, 0) : new FormAttachment(under, margin);
    label.setLayoutData(fdLabel);

    PropsUi.setLook(control);
    FormData fdControl = new FormData();
    fdControl.left = new FormAttachment(middle, 0);
    fdControl.right = new FormAttachment(100, 0);
    fdControl.top = under == null ? new FormAttachment(0, 0) : new FormAttachment(under, margin);
    control.setLayoutData(fdControl);
  }

  private ValueOrFieldControl createValueInput(
      Composite row, String labelText, EditorKind kind, String... extensions) {
    Composite editor = createRowEditor(row, labelText, null, 1);
    Composite statusArea = new Composite(row, SWT.NONE);
    GridLayout statusLayout = new GridLayout(1, false);
    statusLayout.marginWidth = 0;
    statusLayout.marginHeight = 0;
    statusArea.setLayout(statusLayout);
    PropsUi.setLook(statusArea);

    Label status = new Label(statusArea, SWT.WRAP);
    PropsUi.setLook(status);
    status.setForeground(row.getDisplay().getSystemColor(SWT.COLOR_DARK_RED));
    GridData statusData = new GridData(SWT.FILL, SWT.CENTER, true, false);
    statusData.widthHint = 0;
    statusData.exclude = true;
    status.setLayoutData(statusData);
    status.setVisible(false);
    FormData statusAreaData = new FormData();
    statusAreaData.left = new FormAttachment(props.getMiddlePct());
    statusAreaData.right = new FormAttachment(100);
    statusAreaData.top = new FormAttachment(editor.getParent(), 0);
    statusArea.setLayoutData(statusAreaData);

    var builder = ValueOrFieldControl.builder(editor, variables)
        .editor(kind)
        .fieldProvider(this::previousFieldNames)
        .onChange(input::setChanged);
    if (kind != EditorKind.TEXT) {
      builder.fileExtensions(extensions)
          .browseStrategy((parent, vars, value, mode, filters, names) ->
              browseLocalFile(parent, value, mode, filters));
    }
    ValueOrFieldControl control = builder.onStatus(message -> {
      status.setText(message);
      statusData.exclude = message.isEmpty();
      status.setVisible(!message.isEmpty());
      row.getParent().layout(true, true);
    }).build();
    control.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, true));
    return control;
  }

  private static Composite createRow(Composite parent, Control under) {
    Composite row = new Composite(parent, SWT.NONE);
    PropsUi.setLook(row);
    row.setLayout(new FormLayout());
    FormData rowData = new FormData();
    rowData.left = new FormAttachment(0);
    rowData.right = new FormAttachment(100);
    rowData.top = under == null
        ? new FormAttachment(0)
        : new FormAttachment(under, PropsUi.getMargin());
    row.setLayoutData(rowData);
    return row;
  }

  private Composite createRowEditor(Composite parent, String labelText, Control under, int columns) {
    int margin = PropsUi.getMargin();
    Composite row = createRow(parent, under);

    Label label = new Label(row, SWT.RIGHT);
    label.setText(labelText);
    PropsUi.setLook(label);
    Composite editor = new Composite(row, SWT.NONE);
    PropsUi.setLook(editor);
    GridLayout grid = new GridLayout(columns, false);
    grid.marginWidth = 0;
    grid.marginHeight = 0;
    grid.horizontalSpacing = margin;
    editor.setLayout(grid);

    int middle = props.getMiddlePct();
    FormData editorData = new FormData();
    editorData.left = new FormAttachment(middle);
    editorData.right = new FormAttachment(100);
    editorData.top = new FormAttachment(0);
    editorData.bottom = new FormAttachment(100);
    editor.setLayoutData(editorData);
    FormData labelData = new FormData();
    labelData.left = new FormAttachment(0);
    labelData.right = new FormAttachment(middle, -margin);
    labelData.top = new FormAttachment(editor, 0, SWT.CENTER);
    label.setLayoutData(labelData);
    return editor;
  }

  private static Button addBrowseButton(Composite editor, org.eclipse.swt.widgets.Listener listener) {
    Button button = new Button(editor, SWT.PUSH);
    button.setText(BaseMessages.getString(PKG, "System.Button.Browse"));
    PropsUi.setLook(button);
    button.setLayoutData(new GridData(SWT.BEGINNING, SWT.CENTER, false, false));
    button.addListener(SWT.Selection, listener);
    return button;
  }

  private String[] previousFieldNames() throws HopTransformException {
    var fields = pipelineMeta.getPrevTransformFields(variables, transformName);
    return fields == null ? new String[0] : fields.getFieldNames();
  }

  private static Optional<String> browseLocalFile(
      Shell parent, String value, EditorKind editor, String[] extensions) {
    boolean save = editor == EditorKind.FILE_SAVE;
    FileDialog dialog = new FileDialog(parent, save ? SWT.SAVE : SWT.OPEN);
    dialog.setFilterExtensions(extensions);
    if (save) {
      dialog.setOverwrite(true);
    }
    if (!value.isEmpty()) {
      dialog.setFileName(value);
    }
    return Optional.ofNullable(dialog.open());
  }

  private void browseDirectory(TextVar textVar) {
    DirectoryDialog dialog = new DirectoryDialog(shell, SWT.OPEN);
    String currentPath = textVar.getText();
    if (currentPath != null && !currentPath.isEmpty()) {
      dialog.setFilterPath(currentPath);
    }
    String path = dialog.open();
    if (path != null) {
      textVar.setText(path);
      input.setChanged();
    }
  }

  private void normalizeStoredWindowSize() {
    WindowProperty windowProperty = props.getScreen(shell.getText());
    if (windowProperty == null) {
      props.setScreen(new WindowProperty(shell.getText(), false, -1, -1, 980, 760));
      return;
    }

    Rectangle clientArea = shell.getDisplay().getPrimaryMonitor().getClientArea();
    int maxHeight = (int) (clientArea.height * 0.9);
    int maxWidth = (int) (clientArea.width * 0.95);
    boolean changed = false;

    if (windowProperty.getHeight() > maxHeight) {
      windowProperty.setHeight(760);
      changed = true;
    }
    if (windowProperty.getHeight() <= 0) {
      windowProperty.setHeight(760);
      changed = true;
    }
    if (windowProperty.getWidth() > maxWidth) {
      windowProperty.setWidth(980);
      changed = true;
    }
    if (windowProperty.getWidth() <= 0) {
      windowProperty.setWidth(980);
      changed = true;
    }
    if (windowProperty.isMaximized()) {
      windowProperty.setMaximized(false);
      changed = true;
    }

    if (changed) {
      props.setScreen(windowProperty);
    }
  }

  private void enableDisableControls() {
    boolean isPg = "ILI2PG".equalsIgnoreCase(wFlavor.getText());
    wConnection.setEnabled(isPg);
    wSchemaName.setEnabled(isPg);

    wGpkgTarget.setEnabled(!isPg);
    wImportSource.setEnabled(!"SCHEMA_IMPORT".equalsIgnoreCase(wFunction.getText()));

    boolean createLogFile = wCreateLogFile != null && wCreateLogFile.getSelection();
    if (wLogDirectory != null) {
      wLogDirectory.setEnabled(createLogFile);
    }
    if (wbLogDirectory != null) {
      wbLogDirectory.setEnabled(createLogFile);
    }
    if (wOutputLogFilePathField != null) {
      wOutputLogFilePathField.setEnabled(createLogFile);
    }
  }

  private void getData() {
    wTransformName.setText(transformName == null ? "" : transformName);

    wFlavor.setText(input.getFlavor() == null ? "ILI2GPKG" : input.getFlavor());
    wFunction.setText(input.getFunction() == null ? "IMPORT" : input.getFunction());

    wConnection.setText(input.getConnectionName() == null ? "" : input.getConnectionName());
    wGpkgTarget.setValue(
        new ValueOrField(input.getGpkgTargetMode(), input.getGpkgFilePath(), input.getGpkgFileField()));
    wSchemaName.setText(input.getSchemaName() == null ? "" : input.getSchemaName());

    wImportSource.setValue(new ValueOrField(
        input.getImportSourceMode(), input.getImportFilePath(), input.getImportFileField()));

    wModelName.setText(input.getModelName() == null ? "" : input.getModelName());
    wModelDir.setText(input.getModelDir() == null ? "" : input.getModelDir());
    wDefaultSrsCode.setText(input.getDefaultSrsCode() == null ? "2056" : input.getDefaultSrsCode());

    wImplicitSchemaImport.setSelection(input.isImplicitSchemaImport());
    wStrokeArcs.setSelection(input.isStrokeArcs());
    wNameByTopic.setSelection(input.isNameByTopic());
    wDisableValidation.setSelection(input.isDisableValidation());
    wFailOnError.setSelection(input.isFailOnError());

    wDataset.setValue(
        new ValueOrField(input.getDatasetMode(), input.getDatasetName(), input.getDatasetField()));

    wOutputConnectionField.setText(
        input.getOutputConnectionField() == null ? "ili2db_connection" : input.getOutputConnectionField());
    wOutputTargetFileField.setText(
        input.getOutputTargetFileField() == null ? "ili2db_target_file" : input.getOutputTargetFileField());
    wOutputDatabaseSchemaField.setText(
        input.getOutputDatabaseSchemaField() == null
            ? "ili2db_database_schema"
            : input.getOutputDatabaseSchemaField());
    wCreateLogFile.setSelection(input.isCreateLogFile());
    wLogDirectory.setText(input.getLogDirectory() == null ? "" : input.getLogDirectory());
    wOutputLogFilePathField.setText(
        input.getOutputLogFilePathField() == null ? "log_file_path" : input.getOutputLogFilePathField());

    populateOptionsTable(Ili2dbOptionCodec.decode(input.getSerializedOptions()));

    wTransformName.selectAll();
    wTransformName.setFocus();
  }

  private void refreshOptionsTable() {
    List<Ili2dbOptionEntry> current = readOptionsFromTable();
    populateOptionsTable(current);
  }

  private void populateOptionsTable(List<Ili2dbOptionEntry> selectedValues) {
    Map<String, Ili2dbOptionEntry> existing = new LinkedHashMap<>();
    for (Ili2dbOptionEntry entry : selectedValues) {
      if (entry != null && entry.getKey() != null) {
        existing.put(entry.getKey().toLowerCase(Locale.ROOT), entry);
      }
    }

    wOptions.removeAll();

    Ili2dbFlavor flavor = Ili2dbFlavor.fromValue(wFlavor.getText());

    for (Ili2dbOptionDefinition definition : Ili2dbOptionCatalog.allDefinitions()) {
      Ili2dbOptionEntry existingEntry = existing.get(definition.key().toLowerCase(Locale.ROOT));
      boolean applies = definition.appliesTo(flavor);
      boolean enabled = existingEntry != null && existingEntry.isEnabled() && applies;
      String value = existingEntry == null || existingEntry.getValue() == null ? "" : existingEntry.getValue();

      TableItem item =
          wOptions.add(
              definition.key(),
              enabled ? "Y" : "N",
              value,
              definition.type().name(),
              applies
                  ? BaseMessages.getString(PKG, "Ili2dbDialog.Options.Applicable.Yes")
                  : BaseMessages.getString(PKG, "Ili2dbDialog.Options.Applicable.No"));
      if (!applies) {
        item.setForeground(shell.getDisplay().getSystemColor(SWT.COLOR_DARK_GRAY));
      }
    }

    wOptions.removeEmptyRows();
    wOptions.optWidth(true);
  }

  private List<Ili2dbOptionEntry> readOptionsFromTable() {
    List<Ili2dbOptionEntry> entries = new java.util.ArrayList<>();
    for (TableItem item : wOptions.getNonEmptyItems()) {
      String key = item.getText(1);
      if (key == null || key.isBlank()) {
        continue;
      }
      String active = item.getText(2);
      String value = item.getText(3);
      boolean enabled = "Y".equalsIgnoreCase(active) || "TRUE".equalsIgnoreCase(active);

      if (!enabled && (value == null || value.isBlank())) {
        continue;
      }

      entries.add(new Ili2dbOptionEntry(key, enabled, value));
    }
    return entries;
  }

  private void cancel() {
    transformName = null;
    input.setChanged(changed);
    dispose();
  }

  private void openWithFixedShellSize(int width, int height) {
    shell.addListener(
        SWT.Close,
        event -> {
          event.doit = false;
          cancel();
        });
    BaseDialog.addDefaultListeners(shell, c -> ok());
    BaseDialog.addSpacesOnTabs(shell);

    shell.layout(true, true);
    shell.setMaximized(false);
    shell.setMinimized(false);
    shell.setSize(width, height);

    Rectangle clientArea = shell.getDisplay().getPrimaryMonitor().getClientArea();
    if (shell.getParent() != null) {
      clientArea = shell.getParent().getMonitor().getClientArea();
    }
    int x = clientArea.x + Math.max(0, (clientArea.width - width) / 2);
    int y = clientArea.y + Math.max(0, (clientArea.height - height) / 2);
    shell.setLocation(x, y);

    Display display = shell.getDisplay();
    shell.open();
    while (!shell.isDisposed()) {
      if (!display.readAndDispatch()) {
        display.sleep();
      }
    }
  }

  private void ok() {
    if (Utils.isEmpty(wTransformName.getText())) {
      return;
    }

    transformName = wTransformName.getText();

    input.setFlavor(wFlavor.getText());
    input.setFunction(wFunction.getText());

    input.setConnectionName(wConnection.getText());
    ValueOrField gpkgTarget = wGpkgTarget.getValue();
    input.setGpkgTargetMode(gpkgTarget.mode());
    input.setGpkgFilePath(gpkgTarget.configuredValue());
    input.setGpkgFileField(gpkgTarget.fieldName());
    input.setSchemaName(wSchemaName.getText());

    ValueOrField importSource = wImportSource.getValue();
    input.setImportSourceMode(importSource.mode());
    input.setImportFilePath(importSource.configuredValue());
    input.setImportFileField(importSource.fieldName());

    input.setModelName(wModelName.getText());
    input.setModelDir(wModelDir.getText());
    input.setDefaultSrsCode(wDefaultSrsCode.getText());
    input.setImplicitSchemaImport(wImplicitSchemaImport.getSelection());
    input.setStrokeArcs(wStrokeArcs.getSelection());
    input.setNameByTopic(wNameByTopic.getSelection());
    input.setDisableValidation(wDisableValidation.getSelection());
    input.setFailOnError(wFailOnError.getSelection());

    ValueOrField dataset = wDataset.getValue();
    input.setDatasetMode(dataset.mode());
    input.setDatasetName(dataset.configuredValue());
    input.setDatasetField(dataset.fieldName());

    input.setOutputConnectionField(wOutputConnectionField.getText());
    input.setOutputTargetFileField(wOutputTargetFileField.getText());
    input.setOutputDatabaseSchemaField(wOutputDatabaseSchemaField.getText());
    input.setCreateLogFile(wCreateLogFile.getSelection());
    input.setLogDirectory(wLogDirectory.getText());
    input.setOutputLogFilePathField(wOutputLogFilePathField.getText());

    input.setSerializedOptions(Ili2dbOptionCodec.encode(readOptionsFromTable()));

    dispose();
  }
}
